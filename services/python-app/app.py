"""
Demo Flask application.

⚠️  This file contains INTENTIONAL security vulnerabilities for use with
    GitHub Advanced Security (GHAS) code-scanning demonstrations.
    DO NOT deploy this in a real environment.

Vulnerabilities present:
  - SQL Injection (CWE-89)       — /users endpoint
  - Command Injection (CWE-78)   — /ping endpoint
  - Path Traversal (CWE-22)      — /file endpoint
"""

import os
import sqlite3
import subprocess
from flask import Flask, request, abort

app = Flask(__name__)

# ---------------------------------------------------------------------------
# Helpers
# ---------------------------------------------------------------------------

def get_db():
    """Return an in-memory SQLite connection (new connection per request)."""
    conn = sqlite3.connect(":memory:")
    conn.execute(
        "CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY, name TEXT, email TEXT)"
    )
    conn.execute("INSERT INTO users (name, email) VALUES ('Alice', 'alice@example.com')")
    conn.execute("INSERT INTO users (name, email) VALUES ('Bob',   'bob@example.com')")
    conn.commit()
    return conn


# ── VULNERABILITY 1: SQL Injection (CWE-89) ──────────────────────────────────
# User-controlled input is interpolated directly into the SQL query string.
# CodeQL query: python/sql-injection
@app.route("/users")
def get_users():
    name = request.args.get("name", "")
    conn = get_db()
    # UNSAFE: attacker can supply: ' OR '1'='1
    query = f"SELECT * FROM users WHERE name = '{name}'"
    rows = conn.execute(query).fetchall()
    return {"users": [dict(zip(["id", "name", "email"], row)) for row in rows]}


# ── VULNERABILITY 2: Command Injection (CWE-78) ──────────────────────────────
# User-controlled input is passed to the shell without sanitisation.
# CodeQL query: python/command-line-injection
@app.route("/ping")
def ping():
    host = request.args.get("host", "")
    # UNSAFE: attacker can supply: 127.0.0.1; cat /etc/passwd
    result = subprocess.check_output("ping -c 1 " + host, shell=True, text=True)
    return {"output": result}


# ── VULNERABILITY 3: Path Traversal (CWE-22) ─────────────────────────────────
# User-controlled filename is used without path normalisation or validation.
# CodeQL query: python/path-injection
@app.route("/file")
def read_file():
    filename = request.args.get("name", "")
    base_dir = os.path.join(os.path.dirname(__file__), "data")
    # UNSAFE: attacker can supply: ../../etc/passwd
    file_path = os.path.join(base_dir, filename)
    if not os.path.isfile(file_path):
        abort(404)
    with open(file_path) as f:
        return {"content": f.read()}


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.environ.get("PORT", 5000)))
