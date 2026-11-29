package com.campushub.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DatabaseConnection creates a connection between Java and MySQL (using JDBC).
 * The URL, username and password are read from the file "db.properties"
 * so that no password is written inside the Java code.
 */
public class DatabaseConnection {

    // The settings file (it lives in src/main/resources)
    private static final String CONFIG_FILE = "db.properties";

    /** Opens a new connection to MySQL. Use it inside try-with-resources so it closes automatically. */
    public static Connection getConnection() throws SQLException {
        Properties settings = loadSettings();
        String url = settings.getProperty("db.url", "").trim();
        String username = settings.getProperty("db.username", "").trim();
        String password = settings.getProperty("db.password", "").trim();
        return DriverManager.getConnection(url, username, password);
    }

    /** Called once at start-up to check that the database settings are correct. */
    public static void testConnection() throws SQLException {
        Connection connection = getConnection();   // throws SQLException if it fails
        connection.close();                        // it worked, so close it again
    }

    /** Reads db.properties from the project resources. */
    private static Properties loadSettings() throws SQLException {
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new SQLException("The file src/main/resources/db.properties was not found. "
                        + "Copy db.properties.example to db.properties and enter your MySQL password.");
            }
            Properties settings = new Properties();
            settings.load(input);
            return settings;
        } catch (IOException e) {
            throw new SQLException("Could not read db.properties: " + e.getMessage(), e);
        }
    }
}
