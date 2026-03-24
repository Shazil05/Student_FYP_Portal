package fyp_portal.database;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * Utility to initialize the Student FYP Portal database.
 * This script creates the database and executes the schema.sql file.
 */
public class DatabaseInit {
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "student_fyp_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Update if you have a password
    private static final String SCHEMA_PATH = "schema.sql";

    public static void main(String[] args) {
        System.out.println("--- Database Initializer ---");

        try {
            // 1. Connect to MySQL server (without specifying DB)
            Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
            Statement stmt = conn.createStatement();

            // 2. Create Database
            System.out.println("Creating database '" + DB_NAME + "'...");
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            stmt.close();
            conn.close();

            // 3. Connect to the new Database
            conn = DriverManager.getConnection(SERVER_URL + DB_NAME, USER, PASSWORD);
            stmt = conn.createStatement();

            // 4. Read and execute schema.sql
            System.out.println("Executing schema from " + SCHEMA_PATH + "...");
            String content = new String(Files.readAllBytes(Paths.get(SCHEMA_PATH)));

            // Split by semicolon to execute individual statements
            // Note: This is a simple split, good enough for standard SQL scripts
            String[] queries = content.split(";");
            int count = 0;
            for (String query : queries) {
                String trimmedQuery = query.trim();
                if (!trimmedQuery.isEmpty()) {
                    stmt.executeUpdate(trimmedQuery);
                    count++;
                }
            }

            System.out.println("Successfully executed " + count + " statements.");
            System.out.println("Database initialization complete!");

            stmt.close();
            conn.close();

        } catch (Exception e) {
            System.err.println("Initialization Failed!");
            System.err.println("Error: " + e.getMessage());
            System.err.println("\nPOSSIBLE CAUSES:");
            System.err.println("1. MySQL service is NOT running (Start it in XAMPP).");
            System.err.println("2. MySQL root password is not empty.");
            System.err.println("3. schema.sql is missing from the project root.");
        }
    }
}
