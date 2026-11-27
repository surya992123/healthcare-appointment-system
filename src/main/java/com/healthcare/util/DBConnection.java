
package com.healthcare.util;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DBConnection {

    private static DBConnection instance;

    private final String url;
    private final String user;
    private final String password;

    private DBConnection() {
        try (InputStream in = getClass()
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (in == null) {
                throw new RuntimeException(
                        "db.properties file not found in resources folder"
                );
            }

            Properties p = new Properties();
            p.load(in);

            url = p.getProperty("db.url");
            user = p.getProperty("db.user");
            password = p.getProperty("db.password");

        } catch (Exception e) {
            throw new RuntimeException(
                    "Cannot load db.properties", e
            );
        }
    }

    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    // A new connection is created every time this method is called.
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}

