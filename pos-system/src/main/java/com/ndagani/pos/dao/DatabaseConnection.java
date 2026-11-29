
package com.ndagani.pos.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to the ndagani_pos database.
 *
 * <p>The URL, user and password are not written in the code. They are read
 * from db.properties on the classpath (src/main/resources), so all three
 * programs share one set of settings.</p>
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    private DatabaseConnection() {
        // Utility class: no objects are created.
    }

    /**
     * Opens a new connection using the settings in db.properties.
     * The caller must close it, preferably with try-with-resources.
     *
     * @return an open connection to the database
     * @throws SQLException if the settings cannot be read or the database
     *                      cannot be reached
     */
    public static Connection getConnection() throws SQLException {
        Properties config = loadConfig();
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password"));
    }

    private static Properties loadConfig() throws SQLException {
        try (InputStream in = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new SQLException(CONFIG_FILE + " was not found on the classpath");
            }
            Properties config = new Properties();
            config.load(in);
            return config;
        } catch (IOException e) {
            throw new SQLException("Could not read " + CONFIG_FILE, e);
        }
    }
}