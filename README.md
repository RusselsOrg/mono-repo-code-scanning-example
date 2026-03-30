> **Data Classification:** Public

# mono-repo-code-scanning-example

A demo monorepo that showcases the configuration and use of
[advanced-security/monorepo-code-scanning-action](https://github.com/advanced-security/monorepo-code-scanning-action)
to run targeted GitHub Advanced Security (GHAS) CodeQL scans across multiple
independent sub-projects within a single repository.

---

## Repository structure

```
.
├── projects.json                        # monorepo-code-scanning-action project map
├── services/
│   ├── nodejs-app/                      # Express app — JS vulnerabilities
│   ├── python-app/                      # Flask app  — Python vulnerabilities
│   └── java-app/                        # Java app   — Java vulnerabilities
└── .github/
    ├── codeql/
    │   └── codeql-config.yml            # Shared CodeQL configuration
    ├── dependabot.yml                   # Dependabot for all ecosystems
    └── workflows/
        ├── codeql-pr.yml                # PR scanning (changes → scan → republish)
        ├── codeql-scheduled.yml         # Nightly whole-repo scan
        └── dependency-review.yml        # Dependency Review on every PR
```

---

## How the monorepo scanning works

The action splits scanning work across three jobs:

```
PR  ──►  changes  ──►  scan (matrix per changed project)
                  ──►  republish-sarif (passes checks for unchanged projects)
```

1. **`changes`** — reads `projects.json`, detects which sub-projects have
   changed files in the PR, and outputs a matrix.
2. **`scan`** — runs a full CodeQL analysis for each changed project in
   parallel, scoping the checkout and analysis to that project's paths.
3. **`republish-sarif`** — copies the most recent SARIF results from the
   target branch for any project that was *not* changed, so required status
   checks always pass without re-running unchanged scans.

A separate **scheduled workflow** scans the entire repo nightly and can be
triggered manually via `workflow_dispatch`.

---

## Project map (`projects.json`)

The `projects.json` file at the repo root defines the sub-project structure:

```json
{
  "javascript": {
    "build-mode": "none",
    "projects": {
      "nodejs-app": { "paths": ["services/nodejs-app"] }
    }
  },
  "python": {
    "build-mode": "none",
    "projects": {
      "python-app": { "paths": ["services/python-app"] }
    }
  },
  "java": {
    "build-mode": "none",
    "projects": {
      "java-app": { "paths": ["services/java-app"] }
    }
  }
}
```

---

## Demo vulnerabilities

Each sub-project contains **intentional vulnerabilities** so that GHAS
findings are visible in the Security tab.

| Sub-project | Language | Vulnerability | CWE |
|-------------|----------|--------------|-----|
| `nodejs-app` | JavaScript | SQL Injection | CWE-89 |
| `nodejs-app` | JavaScript | Reflected XSS | CWE-79 |
| `nodejs-app` | JavaScript | Path Traversal | CWE-22 |
| `python-app` | Python | SQL Injection | CWE-89 |
| `python-app` | Python | Command Injection | CWE-78 |
| `python-app` | Python | Path Traversal | CWE-22 |
| `java-app` | Java | SQL Injection | CWE-89 |
| `java-app` | Java | Path Traversal | CWE-22 |

> ⚠️ **These services must not be deployed in a production environment.**

---

## Getting started

1. **Fork or use this repository as a template.**
2. Enable **GHAS features** under *Settings → Security*:
   - Code scanning (advanced setup is handled by the workflows)
   - Dependabot alerts & security updates
   - Secret scanning & push protection
3. Open a pull request that touches one of the `services/` directories —
   only the affected sub-project will be scanned.
4. Check the *Security → Code scanning* tab to see CodeQL findings grouped
   by project.

---

## References

- [monorepo-code-scanning-action](https://github.com/advanced-security/monorepo-code-scanning-action)
- [CodeQL documentation](https://docs.github.com/en/code-security/code-scanning)
- [SECURITY.md](SECURITY.md) · [CONTRIBUTING.md](CONTRIBUTING.md) · [LICENSE](LICENSE)