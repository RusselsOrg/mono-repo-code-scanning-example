# Node.js Service

A deliberately vulnerable Express application included in this monorepo to demonstrate GitHub Advanced Security (GHAS) code scanning findings.

## Intentional vulnerabilities

| Vulnerability | Location | CWE |
|---|---|---|
| SQL Injection | `src/index.js` – `/users` route | CWE-89 |
| Cross-Site Scripting (reflected XSS) | `src/index.js` – `/search` route | CWE-79 |
| Path Traversal | `src/index.js` – `/file` route | CWE-22 |

> ⚠️ **Do not deploy this application in a production environment.**
