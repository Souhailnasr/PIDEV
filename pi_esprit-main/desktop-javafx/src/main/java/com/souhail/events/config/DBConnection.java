package com.souhail.events.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {

    private static Connection connection;

    private DBConnection() {}

    public static synchronized Connection get() throws SQLException {
        if (connection == null || connection.isClosed()) {
            Properties props = new Properties();
            try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
                if (in == null) {
                    throw new SQLException(
                        "db.properties introuvable dans resources. Copie db.properties.example en db.properties.");
                }
                props.load(in);
            } catch (IOException e) {
                throw new SQLException("Lecture db.properties impossible", e);
            }
            connection = DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password")
            );
        }
        return connection;
    }

    public static void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) {}
            connection = null;
        }
    }
}
