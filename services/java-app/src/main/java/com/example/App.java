package com.example;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Demo Java HTTP application.
 *
 * <p>⚠️  This file contains INTENTIONAL security vulnerabilities for use with
 *     GitHub Advanced Security (GHAS) code-scanning demonstrations.
 *     DO NOT deploy this in a real environment.
 *
 * <p>Vulnerabilities present:
 * <ul>
 *   <li>SQL Injection (CWE-89) — /users endpoint</li>
 *   <li>Path Traversal (CWE-22) — /file endpoint</li>
 * </ul>
 */
public class App {

    private static Connection setupDb() throws Exception {
        Connection conn = DriverManager.getConnection("jdbc:sqlite::memory:");
        Statement st = conn.createStatement();
        st.execute("CREATE TABLE users (id INTEGER PRIMARY KEY, name TEXT, email TEXT)");
        st.execute("INSERT INTO users (name, email) VALUES ('Alice', 'alice@example.com')");
        st.execute("INSERT INTO users (name, email) VALUES ('Bob',   'bob@example.com')");
        return conn;
    }

    public static void main(String[] args) throws Exception {
        Connection db = setupDb();
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // ── VULNERABILITY 1: SQL Injection (CWE-89) ──────────────────────────
        // User-controlled query parameter concatenated into SQL string.
        // CodeQL query: java/sql-injection
        server.createContext("/users", exchange -> {
            String query = exchange.getRequestURI().getQuery(); // e.g. name=Alice
            String name = (query != null && query.startsWith("name="))
                    ? query.substring(5)
                    : "";
            // UNSAFE: attacker can supply: ' OR '1'='1
            String sql = "SELECT * FROM users WHERE name = '" + name + "'";
            StringBuilder response = new StringBuilder("[");
            try (Statement st = db.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    response.append("{\"id\":").append(rs.getInt("id"))
                            .append(",\"name\":\"").append(rs.getString("name")).append("\"}")
                            .append(",");
                }
            } catch (Exception e) {
                response = new StringBuilder("{\"error\":\"" + e.getMessage() + "\"}");
            }
            if (response.charAt(response.length() - 1) == ',') {
                response.deleteCharAt(response.length() - 1);
            }
            response.append("]");
            byte[] bytes = response.toString().getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        // ── VULNERABILITY 2: Path Traversal (CWE-22) ─────────────────────────
        // User-controlled filename is used without canonicalisation.
        // CodeQL query: java/path-injection
        server.createContext("/file", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            String filename = (query != null && query.startsWith("name="))
                    ? query.substring(5)
                    : "";
            // UNSAFE: attacker can supply: ../../etc/passwd
            java.io.File file = new java.io.File("data/" + filename);
            byte[] bytes;
            int status;
            if (file.exists() && file.isFile()) {
                bytes = java.nio.file.Files.readAllBytes(file.toPath());
                status = 200;
            } else {
                bytes = "Not found".getBytes();
                status = 404;
            }
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.start();
        System.out.println("java-app listening on port " + port);
    }
}
