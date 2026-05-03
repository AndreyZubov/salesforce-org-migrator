# Contributing

Thanks for your interest in contributing! This document covers the workflow, coding
standards, and review expectations for this repository.

## Getting started

1. Fork the repo and clone your fork.
2. Create a feature branch: `git checkout -b feat/short-description`.
3. Follow the [Quickstart](README.md#quickstart) to run the project locally.
4. Make your changes with tests.
5. Open a pull request against `main`.

## Branch and commit conventions

- Branch names: `feat/...`, `fix/...`, `chore/...`, `docs/...`, `refactor/...`.
- Commits follow [Conventional Commits](https://www.conventionalcommits.org/):
  `feat(scope): summary`, `fix(scope): summary`, etc.
- Keep commits small and focused; rebase to a clean history before review.

## Coding standards

- Java 21, Spring Boot 3.x.
- Format with Spotless: `./mvnw spotless:apply`.
- Public APIs require Javadoc on the *why*, not the *what*.
- Prefer constructor injection; no field injection.
- Hexagonal layout — `migrator-core` and `migrator-engine` must not depend on adapter
  modules (`migrator-sfdc`, `migrator-staging`, `migrator-auth`).
- All code comments and identifiers must be in English.

## Tests

- Run unit and integration tests: `./mvnw verify`.
- Integration tests use Testcontainers (Docker required).
- Salesforce HTTP interactions are stubbed with WireMock — tests must not hit a real
  org.
- New code without tests will not be merged. Bug fixes must include a regression test.

## Pull request checklist

- [ ] Linked to an issue (or includes context if not).
- [ ] CI is green.
- [ ] Tests added or updated.
- [ ] DB schema changes ship as a new Flyway migration (never edit applied migrations).
- [ ] CHANGELOG.md updated under `## [Unreleased]`.

## Reporting bugs / requesting features

Use the issue templates in `.github/ISSUE_TEMPLATE/`. Security issues — see
[SECURITY.md](SECURITY.md). Do not file security issues publicly.

## Code review

- One approval required for most changes.
- Two approvals required for changes to `migrator-auth/**` (credentials handling) and
  CI workflows.
- Reviewers should respond within two business days.
