> **Data Classification:** Public

# Security Policy

## Supported Versions

Only the `main` branch is actively maintained and scanned.

| Branch | Supported |
|--------|-----------|
| `main` | ✅ Yes    |
| others | ❌ No     |

## Reporting a Vulnerability

> ⚠️ **Do not** open a public GitHub Issue to report security vulnerabilities.

Please use [GitHub Security Advisories](../../security/advisories/new) to
report vulnerabilities privately. We will respond within **5 business days**.

## Active Security Controls

| Control | Status |
|---------|--------|
| CodeQL scanning (PR + scheduled) | ✅ Enabled |
| Dependency Review on every PR | ✅ Enabled |
| Dependabot alerts | ✅ Enabled |
| Dependabot security updates | ✅ Enabled |
| Secret scanning | ✅ Enabled |
| Push protection | ✅ Enabled |

## Intentional Vulnerabilities

This repository contains **intentionally vulnerable code** under `services/`
for demonstration purposes. These are not real security issues to be fixed —
they exist to show how GHAS detects and surfaces vulnerabilities.

See each sub-project's `README.md` for a full list of intentional findings.
