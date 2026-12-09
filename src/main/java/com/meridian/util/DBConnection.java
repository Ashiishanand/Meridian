package com.meridian.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates JDBC connections to MySQL using the settings in db.properties.
 *
 * A value written as ${NAME} is read from the environment variable NAME,
 * so the real database password never has to be committed to the repository.
 */
public final class DBConnection {

    private static final Properties PROPS = new Properties();

    // Load db.properties and the MySQL driver once, when the class is first used
    static {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties not found on classpath");
            }
            PROPS.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    // Utility class, no instances
    private DBConnection() { }

    /** Replaces a ${ENV_VAR} placeholder with the value of that environment variable. */
    private static String resolve(String value) {
        if (value != null && value.startsWith("${") && value.endsWith("}")) {
            String env = System.getenv(value.substring(2, value.length() - 1));
            return env == null ? "" : env;
        }
        return value;
    }

    /**
     * Opens a new connection. Callers close it with try-with-resources.
     *
     * @return an open connection to the meridian database
     * @throws SQLException if MySQL cannot be reached or the login is wrong
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                resolve(PROPS.getProperty("db.url")),
                resolve(PROPS.getProperty("db.user")),
                resolve(PROPS.getProperty("db.password")));
    }
}