package com.banking.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads database configuration from application.properties on the classpath.
 * Credentials never appear in source code.
 */
public class DatabaseConfig {

    private static final Properties props = new Properties();

    static {
        try (InputStream in = DatabaseConfig.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (in == null) {
                throw new RuntimeException(
                        "application.properties not found on classpath. " +
                        "Copy application.properties.example to application.properties " +
                        "and fill in your database credentials.");
            }
            props.load(in);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
    }

    public static String getUrl() {
        return props.getProperty("db.url");
    }

    public static String getUsername() {
        return props.getProperty("db.username");
    }

    public static String getPassword() {
        return props.getProperty("db.password");
    }

    public static int getPoolSize() {
        String val = props.getProperty("db.pool.size", "10");
        return Integer.parseInt(val);
    }

    private DatabaseConfig() {}
}
