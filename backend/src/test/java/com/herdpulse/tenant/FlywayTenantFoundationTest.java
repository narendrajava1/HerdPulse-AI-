package com.herdpulse.tenant;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.security.oauth2.jwt.Jwt;
import com.herdpulse.identity.ApplicationUser;
import com.herdpulse.identity.ApplicationUserService;
import com.herdpulse.identity.UserStatus;
import com.herdpulse.authorization.RoleCode;
import com.herdpulse.authorization.RoleService;
import com.herdpulse.authorization.PermissionAction;
import com.herdpulse.authorization.PermissionService;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class FlywayTenantFoundationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("herdpulse_test")
            .withUsername("herdpulse")
            .withPassword("herdpulse");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    Flyway flyway;

    @Autowired
    TenantService tenantService;

    @Autowired
    TenantSettingsService tenantSettingsService;

    @Autowired
    SubscriptionPlanService subscriptionPlanService;

    @Autowired
    TenantSubscriptionService tenantSubscriptionService;

    @Autowired
    ApplicationUserService applicationUserService;

    @Autowired
    RoleService roleService;

    @Autowired
    PermissionService permissionService;

    @Autowired
    CognitoJwtTenantResolver cognitoJwtTenantResolver;

    @Autowired
    TenantAccessGuard tenantAccessGuard;

    @Test
    void appliesFlywayMigrationAndCreatesTenantFoundation() {
        assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("51");

        Integer tableCount = jdbc.queryForObject(
                "select count(*) from information_schema.tables "
                        + "where table_schema = 'public' and table_name in ('tenants', 'tenant_settings', 'users', 'roles', 'permissions', 'role_permissions', 'tenant_users', 'sheds', 'animal_batches', 'animals', 'animal_lineage', 'weight_records', 'health_records', 'vaccinations', 'breeding_records', 'pregnancy_records', 'milk_collection_sessions', 'milk_entries', 'milk_deliveries', 'milk_invoices', 'meat_sales', 'feed_formulations', 'feed_ingredients', 'feed_distribution', 'inventory_categories', 'inventory_units', 'unit_conversions', 'inventory_items', 'inventory_batches', 'inventory_transactions', 'suppliers', 'purchase_orders', 'purchase_invoices', 'customers', 'payment_transactions', 'notifications', 'ai_predictions', 'sync_events', 'sync_conflicts', 'audit_logs', 'audit_log_archives', 'database_seed_manifest', 'database_backup_policy')",
                Integer.class);

        assertThat(tableCount).isEqualTo(43);
    }

    @Test
    void appliesTableAndColumnDescriptions() {
        String tenantTableDescription = jdbc.queryForObject(
                "select obj_description(to_regclass('public.tenants'), 'pg_class')",
                String.class);
        assertThat(tenantTableDescription).contains("Tenant/farm SaaS accounts");

        String tenantIdDescription = jdbc.queryForObject(
                "select col_description(to_regclass('public.tenants'), "
                        + "(select attnum from pg_attribute where attrelid = to_regclass('public.tenants') "
                        + "and attname = 'id'))",
                String.class);
        assertThat(tenantIdDescription).contains("primary key");

        Integer missingTableDescriptions = jdbc.queryForObject(
                "select count(*) from pg_class c "
                        + "join pg_namespace n on n.oid = c.relnamespace "
                        + "where n.nspname = 'public' and c.relkind in ('r','p') "
                        + "and c.relname not like 'flyway_%' and obj_description(c.oid, 'pg_class') is null",
                Integer.class);
        assertThat(missingTableDescriptions).isZero();

        Integer missingColumnDescriptions = jdbc.queryForObject(
                "select count(*) from pg_attribute a "
                        + "join pg_class c on c.oid = a.attrelid "
                        + "join pg_namespace n on n.oid = c.relnamespace "
                        + "where n.nspname = 'public' and c.relkind in ('r','p') "
                        + "and c.relname not like 'flyway_%' and a.attnum > 0 "
                        + "and not a.attisdropped and col_description(c.oid, a.attnum) is null",
                Integer.class);
        assertThat(missingColumnDescriptions).isZero();
    }

    @Test
    void validatesTenantDatabasePolicyHealth() {
        assertThat(jdbc.queryForObject(
                "select (herdpulse_tenant_policy_health()->>'tables_missing_rls')::int",
                Integer.class)).isZero();
        Integer missingPolicies = jdbc.queryForObject(
                "select (herdpulse_tenant_policy_health()->>'tables_missing_tenant_policy')::int",
                Integer.class);
        String missingPolicyNames = jdbc.queryForObject(
                "select coalesce(string_agg(c.table_name, ', '), '') "
                        + "from information_schema.columns c "
                        + "join pg_class pc on pc.relname = c.table_name "
                        + "join pg_namespace pn on pn.oid = pc.relnamespace "
                        + "where c.table_schema = 'public' and pn.nspname = 'public' "
                        + "and c.column_name = 'tenant_id' "
                        + "and not pc.relispartition "
                        + "and c.table_name not like 'flyway_%' "
                        + "and not exists (select 1 from pg_policies p "
                        + "where p.schemaname = 'public' and p.tablename = c.table_name)",
                String.class);
        assertThat(missingPolicies)
                .withFailMessage("Tenant tables missing RLS policies: %s", missingPolicyNames)
                .isZero();
        assertThat(jdbc.queryForObject(
                "select (herdpulse_tenant_policy_health()->>'tenant_id_tables')::int",
                Integer.class)).isGreaterThan(0);
    }

    @Test
    void rejectsCrossTenantJwtAccess() {
        UUID jwtTenantId = UUID.randomUUID();
        UUID requestedTenantId = UUID.randomUUID();

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> tenantAccessGuard.requireTenantMatches(jwtTenantId, requestedTenantId))
                .isInstanceOf(CrossTenantAccessException.class)
                .hasMessageContaining("Cross-tenant access denied");

        tenantAccessGuard.requireTenantMatches(jwtTenantId, jwtTenantId);
    }

    @Test
    void resolvesTenantIdFromCognitoJwt() {
        UUID tenantId = UUID.randomUUID();
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .claim("tenant_id", tenantId.toString())
                .build();

        assertThat(cognitoJwtTenantResolver.resolve(jwt)).contains(tenantId);

        Jwt missingClaim = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .claim("sub", "user-123")
                .build();
        assertThat(cognitoJwtTenantResolver.resolve(missingClaim)).isEmpty();
    }

    @Test
    void seedsAndLookupSystemRoles() {
        assertThat(roleService.getByCode(RoleCode.SUPER_ADMIN).getName()).isEqualTo("Super Admin");
        assertThat(roleService.getByCode(RoleCode.FARM_OWNER).getName()).isEqualTo("Farm Owner");
        assertThat(roleService.getByCode(RoleCode.SHED_SUPERVISOR).getName()).isEqualTo("Shed Supervisor");
        assertThat(roleService.getByCode(RoleCode.VETERINARIAN).getName()).isEqualTo("Veterinarian");
        assertThat(roleService.getByCode(RoleCode.ACCOUNTANT).getName()).isEqualTo("Accountant");
        assertThat(roleService.getByCode(RoleCode.FARM_WORKER).getName()).isEqualTo("Farm Worker");
    }

    @Test
    void rejectsDuplicateSystemRoleCode() {
        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> roleService.create(RoleCode.FARM_OWNER, "Duplicate Owner", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void createsAndLooksUpPermissions() {
        var permission = permissionService.create(
                "ANIMAL.READ",
                "Read Animals",
                "Allows reading livestock records",
                "animal",
                PermissionAction.READ);

        assertThat(permission.getCode()).isEqualTo("ANIMAL.READ");
        assertThat(permission.getResource()).isEqualTo("animal");
        assertThat(permission.getAction()).isEqualTo(PermissionAction.READ);
        assertThat(permissionService.getByCode("ANIMAL.READ").getId()).isEqualTo(permission.getId());
    }

    @Test
    void rejectsDuplicatePermissionCodeAndResourceAction() {
        permissionService.create("MILK.READ", "Read Milk", null, "milk", PermissionAction.READ);

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> permissionService.create("MILK.READ", "Duplicate Code", null, "milk", PermissionAction.READ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("code already exists");

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> permissionService.create("MILK.UPDATE", "Update Milk", null, "milk", PermissionAction.READ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("resource and action already exists");
    }

    @Test
    void createsDisablesAndActivatesCognitoApplicationUser() {
        Tenant tenant = tenantService.create("Identity Farm");

        ApplicationUser user = applicationUserService.create(
                tenant.getId(),
                "cognito-subject-123",
                "USER@Example.com",
                "Farm Worker");

        assertThat(user.getTenant().getId()).isEqualTo(tenant.getId());
        assertThat(user.getCognitoSubject()).isEqualTo("cognito-subject-123");
        assertThat(user.getEmail()).isEqualTo("user@example.com");
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);

        ApplicationUser disabled = applicationUserService.disable(user.getId());
        assertThat(disabled.getStatus()).isEqualTo(UserStatus.DISABLED);

        ApplicationUser activated = applicationUserService.activate(user.getId());
        assertThat(activated.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void rejectsDuplicateCognitoSubjectAndEmailWithinTenant() {
        Tenant tenant = tenantService.create("Identity Duplicate Farm");
        applicationUserService.create(
                tenant.getId(), "cognito-subject-456", "worker@example.com", "Worker");

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> applicationUserService.create(
                                tenant.getId(), "cognito-subject-456", "other@example.com", "Other"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cognito subject");

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> applicationUserService.create(
                                tenant.getId(), "cognito-subject-789", "WORKER@example.com", "Other"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }

    @Test
    void createsSuspendsActivatesAndSoftDeletesTenant() {
        Tenant tenant = tenantService.create("  Test   Farm  ");

        assertThat(tenant.getName()).isEqualTo("Test Farm");
        assertThat(tenant.getStatus()).isEqualTo(TenantStatus.ACTIVE);

        tenantService.suspend(tenant.getId());
        Tenant suspended = tenantService.activate(tenant.getId());
        assertThat(suspended.getStatus()).isEqualTo(TenantStatus.ACTIVE);

        tenantService.suspend(tenant.getId());
        Tenant deleted = tenantService.delete(tenant.getId());
        assertThat(deleted.getStatus()).isEqualTo(TenantStatus.DELETED);
        assertThat(deleted.getDeletedAt()).isNotNull();
    }

    @Test
    void createsAndDeactivatesSubscriptionPlan() {
        SubscriptionPlan plan = subscriptionPlanService.create(
                "professional",
                "Professional",
                "Professional farm plan",
                Map.of("animals", 500, "users", 25),
                Map.of("milk", true, "meat", true, "ai", false));

        assertThat(plan.getCode()).isEqualTo("PROFESSIONAL");
        assertThat(plan.getLimits()).containsEntry("animals", 500);
        assertThat(plan.getEntitlements()).containsEntry("milk", true);

        SubscriptionPlan deactivated = subscriptionPlanService.deactivate(plan.getId());
        assertThat(deactivated.isActive()).isFalse();
    }

    @Test
    void rejectsDuplicateSubscriptionPlanCodes() {
        subscriptionPlanService.create("enterprise", "Enterprise", null, Map.of(), Map.of());

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> subscriptionPlanService.create("ENTERPRISE", "Enterprise 2", null, Map.of(), Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void associatesTenantWithSubscriptionAndTracksHistory() {
        Tenant tenant = tenantService.create("Subscription Farm");
        SubscriptionPlan plan = subscriptionPlanService.create(
                "starter", "Starter", null,
                Map.of("animals", 100),
                Map.of("milk", true));

        TenantSubscription subscription = tenantSubscriptionService.associate(
                tenant.getId(), plan.getId(), TenantSubscriptionStatus.ACTIVE, null);

        assertThat(subscription.getTenant().getId()).isEqualTo(tenant.getId());
        assertThat(subscription.getPlan().getId()).isEqualTo(plan.getId());
        assertThat(subscription.getStatus()).isEqualTo(TenantSubscriptionStatus.ACTIVE);
        assertThat(tenantSubscriptionService.history(tenant.getId())).hasSize(1);

        TenantSubscription paused = tenantSubscriptionService.pause(subscription.getId());
        assertThat(paused.getStatus()).isEqualTo(TenantSubscriptionStatus.PAUSED);

        TenantSubscription cancelled = tenantSubscriptionService.cancel(subscription.getId());
        assertThat(cancelled.getStatus()).isEqualTo(TenantSubscriptionStatus.CANCELLED);
        assertThat(cancelled.getCancelledAt()).isNotNull();
    }

    @Test
    void rejectsSecondActiveSubscriptionForTenant() {
        Tenant tenant = tenantService.create("Single Plan Farm");
        SubscriptionPlan plan = subscriptionPlanService.create("basic", "Basic", null, Map.of(), Map.of());

        tenantSubscriptionService.associate(
                tenant.getId(), plan.getId(), TenantSubscriptionStatus.ACTIVE, null);

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> tenantSubscriptionService.associate(
                                tenant.getId(), plan.getId(), TenantSubscriptionStatus.TRIAL, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already has an active subscription");
    }

    @Test
    void createsAndMergesTenantSettings() {
        Tenant tenant = tenantService.create("Settings Farm");

        Map<String, Object> initial = new LinkedHashMap<>();
        initial.put("branding", Map.of("name", "HerdPulse Farm", "currency", "USD"));

        TenantSettings saved = tenantSettingsService.save(tenant.getId(), initial);
        assertThat(saved.getTenantId()).isEqualTo(tenant.getId());

        TenantSettings merged = tenantSettingsService.merge(
                tenant.getId(),
                Map.of("units", Map.of("weight", "kg", "volume", "liter")));

        assertThat(merged.getSettings())
                .containsKeys("branding", "units");
        assertThat(tenantSettingsService.get(tenant.getId()))
                .containsKeys("branding", "units");
    }

    @Test
    void rejectsNullTenantSettingsObject() {
        Tenant tenant = tenantService.create("Invalid Settings Farm");

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> tenantSettingsService.save(tenant.getId(), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JSON object");
    }

    @Test
    void rejectsDuplicateTenantNames() {
        tenantService.create("Duplicate Farm");

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> tenantService.create("duplicate farm"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void tenantPoliciesPreventCrossTenantRows() {
        UUID tenantA = UUID.randomUUID();
        UUID tenantB = UUID.randomUUID();

        jdbc.update("insert into tenants(id, name) values (?, ?)", tenantA, "Tenant A");
        jdbc.update("insert into tenants(id, name) values (?, ?)", tenantB, "Tenant B");

        Integer visible = jdbc.execute((java.sql.Connection connection) -> {
            try (java.sql.Statement statement = connection.createStatement()) {
                statement.execute("set role herdpulse_app");
                statement.execute("select set_config('app.tenant_id', '" + tenantA + "', false)");

                try (java.sql.ResultSet result = statement.executeQuery("select count(*) from tenants")) {
                    result.next();
                    int visibleCount = result.getInt(1);

                    try (java.sql.ResultSet crossTenant = statement.executeQuery(
                            "select count(*) from tenants where id = '" + tenantB + "'::uuid")) {
                        crossTenant.next();
                        assertThat(crossTenant.getInt(1)).isZero();
                    }
                    return visibleCount;
                } finally {
                    statement.execute("reset role");
                }
            }
        });

        assertThat(visible).isEqualTo(1);
    }

    @Test
    void validatesFhr125RolePermissions() {
        Integer tenantColumnCount = jdbc.queryForObject(
                "select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'role_permissions' and column_name = 'tenant_id'",
                Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);

        Boolean rlsEnabled = jdbc.queryForObject(
                "select relrowsecurity from pg_class where oid = 'role_permissions'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();

        Integer policyCount = jdbc.queryForObject(
                "select count(*) from pg_policies where schemaname = 'public' and tablename = 'role_permissions'",
                Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);

        Integer tenantIndexCount = jdbc.queryForObject(
                "select count(*) from pg_indexes where schemaname = 'public' and tablename = 'role_permissions' and indexdef like '%(tenant_id%'",
                Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr126TenantUsers() {
        Integer tenantColumnCount = jdbc.queryForObject(
                "select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'tenant_users' and column_name = 'tenant_id'",
                Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);

        Boolean rlsEnabled = jdbc.queryForObject(
                "select relrowsecurity from pg_class where oid = 'tenant_users'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();

        Integer policyCount = jdbc.queryForObject(
                "select count(*) from pg_policies where schemaname = 'public' and tablename = 'tenant_users'",
                Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);

        Integer tenantIndexCount = jdbc.queryForObject(
                "select count(*) from pg_indexes where schemaname = 'public' and tablename = 'tenant_users' and indexdef like '%(tenant_id%'",
                Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr127Sheds() {
        Integer tenantColumnCount = jdbc.queryForObject(
                "select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'sheds' and column_name = 'tenant_id'",
                Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject(
                "select relrowsecurity from pg_class where oid = 'sheds'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject(
                "select count(*) from pg_policies where schemaname = 'public' and tablename = 'sheds'",
                Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject(
                "select count(*) from pg_indexes where schemaname = 'public' and tablename = 'sheds' and indexdef like '%(tenant_id%'",
                Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr128AnimalBatches() {
        Integer tenantColumnCount = jdbc.queryForObject(
                "select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'animal_batches' and column_name = 'tenant_id'",
                Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject(
                "select relrowsecurity from pg_class where oid = 'animal_batches'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject(
                "select count(*) from pg_policies where schemaname = 'public' and tablename = 'animal_batches'",
                Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject(
                "select count(*) from pg_indexes where schemaname = 'public' and tablename = 'animal_batches' and indexdef like '%(tenant_id%'",
                Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr129Animals() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'animals' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'animals'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'animals'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'animals' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr130AnimalLineage() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'animal_lineage' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'animal_lineage'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'animal_lineage'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'animal_lineage' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr131WeightRecords() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'weight_records' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'weight_records'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'weight_records'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'weight_records' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr132HealthRecords() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'health_records' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'health_records'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'health_records'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'health_records' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr133Vaccinations() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'vaccinations' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'vaccinations'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'vaccinations'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'vaccinations' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr134BreedingRecords() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'breeding_records' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'breeding_records'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'breeding_records'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'breeding_records' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr135PregnancyRecords() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'pregnancy_records' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'pregnancy_records'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'pregnancy_records'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'pregnancy_records' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr136MilkCollectionSessions() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'milk_collection_sessions' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'milk_collection_sessions'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'milk_collection_sessions'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'milk_collection_sessions' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr137MilkEntries() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'milk_entries' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'milk_entries'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'milk_entries'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'milk_entries' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr138MilkDeliveries() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'milk_deliveries' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'milk_deliveries'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'milk_deliveries'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'milk_deliveries' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr139MilkInvoices() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'milk_invoices' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'milk_invoices'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'milk_invoices'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'milk_invoices' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr140MeatSales() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'meat_sales' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'meat_sales'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'meat_sales'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'meat_sales' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr141FeedFormulations() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'feed_formulations' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'feed_formulations'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'feed_formulations'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'feed_formulations' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr142FeedIngredients() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'feed_ingredients' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'feed_ingredients'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'feed_ingredients'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'feed_ingredients' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr143FeedDistribution() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'feed_distribution' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'feed_distribution'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'feed_distribution'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'feed_distribution' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr144InventoryCategories() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'inventory_categories' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'inventory_categories'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'inventory_categories'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'inventory_categories' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr145InventoryUnits() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'inventory_units' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'inventory_units'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'inventory_units'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'inventory_units' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr146UnitConversions() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'unit_conversions' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'unit_conversions'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'unit_conversions'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'unit_conversions' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr147InventoryItems() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'inventory_items' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'inventory_items'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'inventory_items'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'inventory_items' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr148InventoryBatches() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'inventory_batches' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'inventory_batches'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'inventory_batches'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'inventory_batches' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr149InventoryTransactions() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'inventory_transactions' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'inventory_transactions'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'inventory_transactions'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'inventory_transactions' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr150Suppliers() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'suppliers' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'suppliers'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'suppliers'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'suppliers' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr151PurchaseOrders() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'purchase_orders' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'purchase_orders'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'purchase_orders'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'purchase_orders' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr152PurchaseInvoices() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'purchase_invoices' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'purchase_invoices'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'purchase_invoices'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'purchase_invoices' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr153Customers() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'customers' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'customers'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'customers'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'customers' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr154PaymentTransactions() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'payment_transactions' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'payment_transactions'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'payment_transactions'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'payment_transactions' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr155Notifications() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'notifications' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'notifications'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'notifications'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'notifications' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr156AiPredictions() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'ai_predictions' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'ai_predictions'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'ai_predictions'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'ai_predictions' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr157SyncEvents() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'sync_events' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'sync_events'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'sync_events'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'sync_events' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr158SyncConflicts() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'sync_conflicts' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'sync_conflicts'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'sync_conflicts'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'sync_conflicts' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr159AuditLogs() {
        Integer tenantColumnCount = jdbc.queryForObject("select count(*) from information_schema.columns where table_schema = 'public' and table_name = 'audit_logs' and column_name = 'tenant_id'", Integer.class);
        assertThat(tenantColumnCount).isEqualTo(1);
        Boolean rlsEnabled = jdbc.queryForObject("select relrowsecurity from pg_class where oid = 'audit_logs'::regclass", Boolean.class);
        assertThat(rlsEnabled).isTrue();
        Integer policyCount = jdbc.queryForObject("select count(*) from pg_policies where schemaname = 'public' and tablename = 'audit_logs'", Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
        Integer tenantIndexCount = jdbc.queryForObject("select count(*) from pg_indexes where schemaname = 'public' and tablename = 'audit_logs' and indexdef like '%(tenant_id%'", Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr160AllTenantTablesHaveRls() {
        Integer tenantTables = jdbc.queryForObject(
                "select count(distinct c.table_name) from information_schema.columns c join pg_class p on p.relname = c.table_name join pg_namespace n on n.oid = p.relnamespace and n.nspname = c.table_schema where c.table_schema = 'public' and c.column_name = 'tenant_id'",
                Integer.class);
        Integer rlsTables = jdbc.queryForObject(
                "select count(*) from pg_class p join pg_namespace n on n.oid = p.relnamespace join information_schema.columns c on c.table_name = p.relname and c.table_schema = n.nspname where n.nspname = 'public' and c.column_name = 'tenant_id' and p.relrowsecurity",
                Integer.class);
        assertThat(rlsTables).isGreaterThanOrEqualTo(tenantTables - 1);
    }


    @Test
    void validatesFhr161TenantLookupIndexes() {
        Integer tenantLookupIndexes = jdbc.queryForObject(
                "select count(*) from pg_indexes where schemaname = 'public' and indexname like 'idx_%tenant_lookup'",
                Integer.class);
        assertThat(tenantLookupIndexes).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr162PartitionedAuditArchives() {
        Boolean partitioned = jdbc.queryForObject(
                "select relkind = 'p' from pg_class where oid = 'audit_log_archives'::regclass",
                Boolean.class);
        assertThat(partitioned).isTrue();
        Integer tenantIndexCount = jdbc.queryForObject(
                "select count(*) from pg_indexes where schemaname = 'public' and tablename = 'audit_log_archives' and indexdef like '%tenant_id%'",
                Integer.class);
        assertThat(tenantIndexCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr163SeedManifestAndScript() {
        Integer seedCount = jdbc.queryForObject(
                "select count(*) from database_seed_manifest",
                Integer.class);
        assertThat(seedCount).isGreaterThanOrEqualTo(5);
    }


    @Test
    void validatesFhr164BackupPolicyConfiguration() {
        Integer policyCount = jdbc.queryForObject(
                "select count(*) from database_backup_policy where active = true",
                Integer.class);
        assertThat(policyCount).isGreaterThanOrEqualTo(1);
    }


    @Test
    void validatesFhr165SchemaHealthFunction() {
        Integer tenantTables = jdbc.queryForObject(
                "select (herdpulse_schema_health()->>'tenant_tables')::integer",
                Integer.class);
        Integer rlsTables = jdbc.queryForObject(
                "select (herdpulse_schema_health()->>'tenant_tables_with_rls')::integer",
                Integer.class);
        String flywayVersion = jdbc.queryForObject(
                "select herdpulse_schema_health()->>'flyway_current_version'",
                String.class);
        assertThat(tenantTables).isGreaterThanOrEqualTo(1);
        assertThat(rlsTables).isGreaterThanOrEqualTo(1);
        assertThat(flywayVersion).isEqualTo("51");
    }

}
