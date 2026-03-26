# Java Service

A deliberately vulnerable Java application included in this monorepo to demonstrate GitHub Advanced Security (GHAS) code scanning findings.

## Intentional vulnerabilities

| Vulnerability | Location | CWE |
|---|---|---|
| SQL Injection | `UserServlet.java` | CWE-89 |
| Path Traversal | `FileServlet.java` | CWE-22 |
| Unsafe Deserialization | `DeserializeServlet.java` | CWE-502 |

> ⚠️ **Do not deploy this application in a production environment.**
