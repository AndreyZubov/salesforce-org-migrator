# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Initial project scaffold: Maven multi-module backend
  (`migrator-core`, `migrator-sfdc`, `migrator-auth`, `migrator-staging`,
  `migrator-engine`, `migrator-cli`, `migrator-app`).
- JWT Bearer OAuth flow for authenticating against Salesforce orgs.
- Salesforce REST client (`describeGlobal`, `describeSObject`) and Bulk API 2.0 client
  skeleton.
- Postgres staging layer for ID mapping, with Flyway baseline migration.
- Picocli-based CLI with `describe` subcommand listing all queryable SObjects in a
  configured org.
- Docker Compose for local PostgreSQL.
- Multi-stage Dockerfile producing a small runtime image.
- GitHub Actions workflows: build/test, CodeQL.
- Spotless formatter configuration (Google Java Format AOSP).

[Unreleased]: https://github.com/andreyzubov/salesforce-org-migrator/compare/HEAD...HEAD
