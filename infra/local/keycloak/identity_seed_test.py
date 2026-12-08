import json
import re
import unittest
from pathlib import Path

REALM_FILE = Path(__file__).parent / "realm-herdpulse.json"
BACKEND_ROLES = {
    "SUPER_ADMIN",
    "FARM_OWNER",
    "SHED_SUPERVISOR",
    "VETERINARIAN",
    "ACCOUNTANT",
    "FARM_WORKER",
}
UUID_PATTERN = re.compile(r"^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")


class IdentitySeedTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.realm = json.loads(REALM_FILE.read_text(encoding="utf-8"))

    def client_by_id(self, client_id):
        return next(client for client in self.realm["clients"] if client["clientId"] == client_id)

    def test_realm_exposes_api_and_web_clients_with_pkce(self):
        self.assertEqual(self.realm["realm"], "herdpulse")
        self.assertEqual(self.realm["sslRequired"], "none")

        api = self.client_by_id("herdpulse-api")
        self.assertTrue(api["publicClient"])
        self.assertTrue(api["directAccessGrantsEnabled"])
        self.assertFalse(api["standardFlowEnabled"])
        self.assertEqual(api["attributes"]["pkce.code.challenge.method"], "S256")

        web = self.client_by_id("herdpulse-web")
        self.assertTrue(web["publicClient"])
        self.assertTrue(web["standardFlowEnabled"])
        self.assertFalse(web["directAccessGrantsEnabled"])
        self.assertIn("http://localhost:3000/*", web["redirectUris"])
        self.assertEqual(web["attributes"]["pkce.code.challenge.method"], "S256")

    def test_every_client_maps_tenant_and_role_claims(self):
        for client in self.realm["clients"]:
            mappers = {mapper["config"]["claim.name"]: mapper for mapper in client["protocolMappers"]}
            self.assertEqual(set(mappers), {"tenant_id", "role"}, client["clientId"])

            tenant_mapper = mappers["tenant_id"]
            self.assertEqual(tenant_mapper["protocolMapper"], "oidc-usermodel-attribute-mapper")
            self.assertEqual(tenant_mapper["config"]["user.attribute"], "tenant_id")
            self.assertEqual(tenant_mapper["config"]["access.token.claim"], "true")
            self.assertEqual(tenant_mapper["config"]["id.token.claim"], "true")

            role_mapper = mappers["role"]
            self.assertEqual(role_mapper["protocolMapper"], "oidc-usermodel-attribute-mapper")
            self.assertEqual(role_mapper["config"]["user.attribute"], "role")
            self.assertEqual(role_mapper["config"]["access.token.claim"], "true")
            self.assertEqual(role_mapper["config"]["id.token.claim"], "true")

    def test_seeds_one_identity_for_every_backend_role(self):
        users = self.realm["users"]

        roles = {user["attributes"]["role"][0] for user in users}
        self.assertTrue(BACKEND_ROLES.issubset(roles))
        self.assertEqual(len({user["email"] for user in users}), len(users))
        self.assertEqual(len({user["username"] for user in users}), len(users))

    def test_seeded_identities_are_usable_for_local_sign_in(self):
        for user in self.realm["users"]:
            self.assertTrue(user["enabled"], user["email"])
            self.assertTrue(user["emailVerified"], user["email"])

            tenant_id = user["attributes"]["tenant_id"][0]
            self.assertRegex(tenant_id, UUID_PATTERN, user["email"])
            role = user["attributes"]["role"][0]
            self.assertTrue(
                role in BACKEND_ROLES or user["email"] == "other.tenant@herdpulse.local",
                user["email"],
            )

            credential = user["credentials"][0]
            self.assertEqual(credential["type"], "password")
            self.assertFalse(credential["temporary"])
            self.assertGreaterEqual(len(credential["value"]), 12)

    def test_cross_tenant_probe_uses_a_different_tenant(self):
        default_tenant = self.realm["users"][0]["attributes"]["tenant_id"][0]
        probe = next(
            user for user in self.realm["users"] if user["email"] == "other.tenant@herdpulse.local"
        )

        self.assertNotEqual(probe["attributes"]["tenant_id"][0], default_tenant)


if __name__ == "__main__":
    unittest.main()
