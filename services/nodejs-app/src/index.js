/**
 * Demo Node.js / Express application.
 *
 * ⚠️  This file contains INTENTIONAL security vulnerabilities for use with
 *     GitHub Advanced Security (GHAS) code-scanning demonstrations.
 *     DO NOT deploy this in a real environment.
 *
 * Vulnerabilities present:
 *   - SQL Injection (CWE-89)  — /users route
 *   - Reflected XSS (CWE-79) — /search route
 *   - Path Traversal (CWE-22) — /file route
 */

"use strict";

const express = require("express");
const sqlite3 = require("sqlite3");
const path = require("path");
const fs = require("fs");

const app = express();
const db = new sqlite3.Database(":memory:");

// Seed an in-memory database with a users table
db.serialize(() => {
  db.run("CREATE TABLE users (id INTEGER PRIMARY KEY, name TEXT, email TEXT)");
  db.run("INSERT INTO users (name, email) VALUES ('Alice', 'alice@example.com')");
  db.run("INSERT INTO users (name, email) VALUES ('Bob',   'bob@example.com')");
});

// ── VULNERABILITY 1: SQL Injection (CWE-89) ──────────────────────────────────
// User-controlled input is concatenated directly into the SQL query.
// CodeQL query: javascript/sql-injection
app.get("/users", (req, res) => {
  const username = req.query.name;
  // UNSAFE: attacker can supply: ' OR '1'='1
  const query = "SELECT * FROM users WHERE name = '" + username + "'";
  db.all(query, (err, rows) => {
    if (err) return res.status(500).send(err.message);
    res.json(rows);
  });
});

// ── VULNERABILITY 2: Reflected XSS (CWE-79) ──────────────────────────────────
// User-controlled input is reflected into an HTML response without escaping.
// CodeQL query: javascript/reflected-xss
app.get("/search", (req, res) => {
  const term = req.query.q;
  // UNSAFE: attacker can supply: <script>alert(1)</script>
  res.send("<html><body>Search results for: " + term + "</body></html>");
});

// ── VULNERABILITY 3: Path Traversal (CWE-22) ─────────────────────────────────
// User-controlled input is used to construct a file path without validation.
// CodeQL query: javascript/path-injection
app.get("/file", (req, res) => {
  const filename = req.query.name;
  // UNSAFE: attacker can supply: ../../etc/passwd
  const filePath = path.join(__dirname, "data", filename);
  fs.readFile(filePath, "utf8", (err, data) => {
    if (err) return res.status(404).send("File not found");
    res.send(data);
  });
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`nodejs-app listening on port ${PORT}`);
});
