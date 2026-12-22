package com.laundrysync.server.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Database {
    private static final Properties PROPS = new Properties();
    static {
        try (InputStream in = Database.class.getResourceAsStream("/application.properties")) {
            if (in != null) PROPS.load(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private Database() {}
    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL",
                PROPS.getProperty("db.url", "jdbc:mysql://localhost:3306/laundry_sync"));
        String user = System.getenv().getOrDefault("DB_USER", PROPS.getProperty("db.user", "root"));
        String pass = System.getenv().getOrDefault("DB_PASSWORD", PROPS.getProperty("db.password", ""));
        return DriverManager.getConnection(url, user, pass);
    }
    public static int serverPort() {
        return Integer.parseInt(PROPS.getProperty("server.port", "8080"));
    }
}
