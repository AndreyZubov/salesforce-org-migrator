# Salesforce Org Migrator

[![CI](https://github.com/andreyzubov/salesforce-org-migrator/actions/workflows/ci.yml/badge.svg)](https://github.com/andreyzubov/salesforce-org-migrator/actions/workflows/ci.yml)
[![CodeQL](https://github.com/andreyzubov/salesforce-org-migrator/actions/workflows/codeql.yml/badge.svg)](https://github.com/andreyzubov/salesforce-org-migrator/actions/workflows/codeql.yml)
[![License: Apache 2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

A focused command-line tool for migrating data **from one Salesforce org to another**.
Resolves object dependencies via topological sort, remaps record IDs through a
Postgres staging layer, and uses external IDs to make migrations idempotent and
re-runnable.

This is **not** a generic ETL tool. It does one thing: move records and their
relationships between Salesforce orgs (sandbox refresh, prod-to-prod merge,
demo-data seeding).

## Features

- Connect to multiple Salesforce orgs using OAuth 2.0 JWT Bearer flow.
- Inspect org schema with `describe` (lists all queryable SObjects).
- Bulk API 2.0 export from source and ingest into target (foundations in place).
- Postgres-backed ID mapping that survives restarts.
- Hexagonal architecture — core domain has no dependency on Salesforce or the
  database.

> **Status:** scaffold and milestone M1 in progress (auth + describe). See
> [`CHANGELOG.md`](CHANGELOG.md) for what currently works.

## Tech stack

**Backend** — Java 21, Spring Boot 3.4, Spring Data JPA, Flyway, Resilience4j,
Picocli, Micrometer.

**Quality** — JUnit 5, Testcontainers, WireMock, Spotless (Google Java Format
AOSP), JaCoCo.

**Infrastructure** — Multi-module Maven, Docker, GitHub Actions.

## Quickstart

### Prerequisites

- JDK 21
- Docker + Docker Compose
- A Salesforce Connected App configured for the JWT Bearer flow on each org you
  want to talk to (see [docs/connected-app.md](docs/connected-app.md))

### Local development

```bash
# Start local Postgres
docker compose up -d

# Build the project
./mvnw -B clean verify

# Run the CLI
./mvnw -B -pl migrator-app -am spring-boot:run -Dspring-boot.run.arguments="describe --org source"
```

The packaged CLI jar is produced at `migrator-app/target/migrator-app-*.jar` and
can be run directly:

```bash
java -jar migrator-app/target/migrator-app-*.jar describe --org source
```

### Configuration

Copy `migrator-app/src/main/resources/application.yml` and provide your org
credentials via environment variables or a profile-specific
`application-{profile}.yml`. Example:

```yaml
migrator:
  orgs:
    - alias: source
      login-url: https://login.salesforce.com
      client-id: ${SOURCE_CLIENT_ID}
      username: ${SOURCE_USERNAME}
      private-key-path: ${SOURCE_PRIVATE_KEY_PATH}
    - alias: target
      login-url: https://login.salesforce.com
      client-id: ${TARGET_CLIENT_ID}
      username: ${TARGET_USERNAME}
      private-key-path: ${TARGET_PRIVATE_KEY_PATH}
```

Never commit private keys, client secrets, or OAuth tokens. The `.gitignore`
already excludes `*.pem`, `*.key`, `secrets/`, and `.env*`.

## Project layout

```
salesforce-org-migrator/
├── migrator-core/      Domain model, ports, dependency-graph algorithms
├── migrator-sfdc/      Salesforce REST + Bulk API 2.0 client (adapter)
├── migrator-auth/      OAuth JWT Bearer flow, token cache (adapter)
├── migrator-staging/   Postgres ID mapping, JPA + Flyway (adapter)
├── migrator-engine/    Orchestration: plan → execute → verify
├── migrator-cli/       Picocli command tree
├── migrator-app/       Spring Boot bootstrap and configuration
└── docs/               Architecture notes and runbooks
```

## Architecture in one paragraph

`migrator-core` defines the domain (orgs, plans, sobjects) and **ports**:
`SObjectClient`, `AuthPort`, `IdMappingPort`. Adapters live in `migrator-sfdc`,
`migrator-auth`, and `migrator-staging`. `migrator-engine` orchestrates them.
`migrator-cli` is the user interface, and `migrator-app` is the Spring Boot
composition root that wires everything together. This keeps the algorithm code
(topological sort, ID remapping) testable in isolation without spinning up
Salesforce or Postgres.

## Documentation

- [Contributing guide](CONTRIBUTING.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Security policy](SECURITY.md)
- [Changelog](CHANGELOG.md)

## License

Apache License 2.0 — see [LICENSE](LICENSE).
