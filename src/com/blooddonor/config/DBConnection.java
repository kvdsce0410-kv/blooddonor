package com.blooddonor.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Manages MySQL JDBC connections using local config/db.properties
 * and safely initializes the blood_donor_finder schema if not present.
 */
public final class DBConnection {

    private static final String CONFIG_PATH = "config/db.properties";
    private static final String SCHEMA_PATH = "sql/schema.sql";

    private static Properties properties;
    private static boolean schemaInitialized = false;

    private DBConnection() {
    }

    public static synchronized Properties getProperties() throws IOException {
        if (properties == null) {
            properties = new Properties();
            File file = new File(CONFIG_PATH);
            if (!file.exists()) {
                throw new IOException("Missing configuration file: " + file.getAbsolutePath());
            }
            try (FileInputStream fis = new FileInputStream(file)) {
                properties.load(fis);
            }
        }
        return properties;
    }

    public static synchronized void reloadProperties() {
        properties = null;
        schemaInitialized = false;
    }

    private static void validateCredentials(Properties props) throws SQLException {
        String user = props.getProperty("db.username", "").trim();
        String pass = props.getProperty("db.password", "");
        if (user.isEmpty() || "YOUR_MYSQL_USERNAME".equals(user) || "YOUR_MYSQL_PASSWORD".equals(pass)) {
            throw new SQLException(
                    "MySQL credentials are not configured yet.\n"
                    + "Please open config/db.properties locally and replace YOUR_MYSQL_USERNAME "
                    + "and YOUR_MYSQL_PASSWORD with your actual MySQL credentials.");
        }
    }

    public static Connection getConnection() throws SQLException {
        Properties props;
        try {
            props = getProperties();
        } catch (IOException e) {
            throw new SQLException("Unable to load database configuration: " + e.getMessage(), e);
        }

        validateCredentials(props);
        ensureSchemaInitialized(props);

        String host = props.getProperty("db.host", "127.0.0.1").trim();
        String port = props.getProperty("db.port", "3306").trim();
        String dbName = props.getProperty("db.name", "blood_donor_finder").trim();
        String user = props.getProperty("db.username", "").trim();
        String pass = props.getProperty("db.password", "");

        String url = String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                host, port, dbName);
        return DriverManager.getConnection(url, user, pass);
    }

    private static synchronized void ensureSchemaInitialized(Properties props) throws SQLException {
        if (schemaInitialized) {
            return;
        }

        String host = props.getProperty("db.host", "127.0.0.1").trim();
        String port = props.getProperty("db.port", "3306").trim();
        String dbName = props.getProperty("db.name", "blood_donor_finder").trim();
        String user = props.getProperty("db.username", "").trim();
        String pass = props.getProperty("db.password", "");

        String serverUrl = String.format(
                "jdbc:mysql://%s:%s/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                host, port);

        try (Connection serverConn = DriverManager.getConnection(serverUrl, user, pass)) {
            boolean dbExists = false;
            try (PreparedStatement ps = serverConn.prepareStatement("SHOW DATABASES LIKE ?")) {
                ps.setString(1, dbName);
                try (ResultSet rs = ps.executeQuery()) {
                    dbExists = rs.next();
                }
            }

            if (!dbExists) {
                try (Statement st = serverConn.createStatement()) {
                    st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName
                            + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                }
            }

            String dbUrl = String.format(
                    "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    host, port, dbName);
            try (Connection dbConn = DriverManager.getConnection(dbUrl, user, pass)) {
                applySchemaStatements(dbConn, dbName);
            }
            schemaInitialized = true;
        }
    }

    private static void applySchemaStatements(Connection dbConn, String dbName) throws SQLException {
        Path schemaFile = Paths.get(SCHEMA_PATH);
        if (!Files.exists(schemaFile)) {
            throw new SQLException("Missing SQL schema file: " + schemaFile.toAbsolutePath());
        }
        String sqlText;
        try {
            sqlText = Files.readString(schemaFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SQLException("Failed to read schema file: " + e.getMessage(), e);
        }

        String[] statements = sqlText.split(";");
        try (Statement st = dbConn.createStatement()) {
            for (String raw : statements) {
                String trimmed = raw.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String upper = trimmed.toUpperCase();
                if (upper.startsWith("CREATE DATABASE") || upper.startsWith("USE ")) {
                    continue;
                }
                st.execute(trimmed);
            }
        }
    }

    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            if (conn == null || conn.isClosed()) {
                throw new SQLException("Database connection could not be established.");
            }
        }
    }
}
