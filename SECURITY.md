# Security Policy

## Supported versions

Only the latest minor release on the `main` branch receives security fixes.

| Version | Supported          |
| ------- | ------------------ |
| latest  | :white_check_mark: |
| < latest| :x:                |

## Reporting a vulnerability

**Do not open a public issue.** Instead, report security vulnerabilities privately:

- Email: **security@example.com** (PGP key on request)
- GitHub: use [private vulnerability reporting](https://docs.github.com/en/code-security/security-advisories/guidance-on-reporting-and-writing-information-about-vulnerabilities/privately-reporting-a-security-vulnerability)

Please include:

- A description of the vulnerability
- Steps to reproduce
- The affected version / commit
- Your assessment of the impact

We will acknowledge receipt within **two business days** and aim to provide a fix or
mitigation timeline within **seven business days**.

## Disclosure policy

We follow a coordinated disclosure model. Once a fix is available we will:

1. Publish a GitHub Security Advisory.
2. Credit the reporter (unless they prefer to remain anonymous).
3. Release a patched version.

## Sensitive material

This tool handles credentials for live Salesforce orgs (JWT signing keys, Connected
App client IDs, OAuth refresh tokens). When reporting issues that touch authentication,
key storage, or token handling, please mark them as security-sensitive.

## Out of scope

- Findings from automated scanners without a working proof-of-concept.
- Issues requiring physical access to a developer machine.
- Vulnerabilities in third-party dependencies that are already publicly disclosed and
  for which we are tracking an upgrade.
