package fyp_portal.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Database class handles all JDBC operations for the Student FYP Portal system.
 * It follows a DAO-style access pattern and centralizes connection management.
 */
public class Database {
    // DATABASE CONNECTION CREDENTIALS - Centralized for easy modification
    private static final String URL = "jdbc:mysql://localhost:3306/student_fyp_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Update with your MySQL password
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("Database Error: MySQL Driver not found. " + e.getMessage());
        }
    }

    /**
     * Establishes a connection to the database.
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Executes a SELECT query and returns the results as a list of maps.
     * Each map represents a row (column_name -> value).
     * 
     * @param sql    The SQL query with placeholders
     * @param params Parameters for the placeholders
     * @return List of result rows
     */
    public List<Map<String, Object>> executeQuery(String sql, Object... params) {
        List<Map<String, Object>> results = new ArrayList<>();
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.put(metaData.getColumnName(i), rs.getObject(i));
                    }
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database Query Error: " + e.getMessage());
        }
        return results;
    }

    /**
     * Executes an INSERT, UPDATE, or DELETE query.
     * 
     * @param sql    The SQL statement with placeholders
     * @param params Parameters for the placeholders
     * @return Number of rows affected, or -1 on error
     */
    public int executeUpdate(String sql, Object... params) {
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Database Update Error: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Executes an INSERT query and returns the auto-generated ID.
     * 
     * @param sql    The SQL statement
     * @param params Parameters
     * @return The generated ID, or -1 on error
     */
    public int executeInsert(String sql, Object... params) {
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0)
                return -1;

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database Insert Error: " + e.getMessage());
        }
        return -1;
    }
}
