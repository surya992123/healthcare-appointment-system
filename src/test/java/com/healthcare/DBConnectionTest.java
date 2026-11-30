
package com.healthcare;

import com.healthcare.util.DBConnection;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class DBConnectionTest {

    @Test
    void testDatabaseConnection() throws SQLException {

        try (Connection connection =
                     DBConnection.getInstance().getConnection()) {

            assertNotNull(connection,
                    "Database connection should not be null");

            assertFalse(connection.isClosed(),
                    "Database connection should be open");

            DatabaseMetaData metaData =
                    connection.getMetaData();

            System.out.println("Database connected successfully!");
            System.out.println("Database: "
                    + metaData.getURL());
        }
    }

    @Test
    void testRequiredTablesExist() throws SQLException {

        try (Connection connection =
                     DBConnection.getInstance().getConnection()) {

            String[] requiredTables = {
                    "person_login",
                    "patient",
                    "doctor",
                    "time_slot",
                    "appointment",
                    "consultation_record",
                    "users"
            };

            DatabaseMetaData metaData =
                    connection.getMetaData();

            for (String table : requiredTables) {

                try (var result = metaData.getTables(
                        "healthcare_test",
                        null,
                        table,
                        new String[]{"TABLE"})) {

                    assertTrue(result.next(),
                            "Table not found: " + table);

                    System.out.println("Found table: " + table);
                }
            }
        }
    }

}
