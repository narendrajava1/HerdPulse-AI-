# HerdPulse API

## Database setup

```bash
docker compose up -d postgres
cd backend
mvn flyway:migrate
mvn spring-boot:run
```

Flyway migrations live in `src/main/resources/db/migration`.

## Tests

```bash
cd backend
mvn test
```

PostgreSQL integration tests use Testcontainers and require Docker.
