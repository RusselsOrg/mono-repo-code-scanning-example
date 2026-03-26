# Python Service

A deliberately vulnerable Flask application included in this monorepo to demonstrate GitHub Advanced Security (GHAS) code scanning findings.

## Intentional vulnerabilities

| Vulnerability | Location | CWE |
|---|---|---|
| SQL Injection | `app.py` – `/users` endpoint | CWE-89 |
| Command Injection | `app.py` – `/ping` endpoint | CWE-78 |
| Path Traversal | `app.py` – `/file` endpoint | CWE-22 |

> ⚠️ **Do not deploy this application in a production environment.**
