# Java Service

A deliberately vulnerable Java application included in this monorepo to demonstrate GitHub Advanced Security (GHAS) code scanning findings.

## Intentional vulnerabilities

| Vulnerability | Location | CWE |
|---|---|---|
| SQL Injection | `App.java` – `/users` endpoint | CWE-89 |
| Path Traversal | `App.java` – `/file` endpoint | CWE-22 |

> ⚠️ **Do not deploy this application in a production environment.**
