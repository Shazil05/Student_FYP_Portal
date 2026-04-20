package fyp_portal.util;

import fyp_portal.database.Database;
import java.sql.*;
import java.io.*;

/**
 * Base test class providing common test utilities and database setup/teardown.
 * All test classes should extend this to ensure consistent test environment.
 */
public class TestBase {
    
    protected Database db;
    protected PrintStream originalOut;
    protected ByteArrayOutputStream capturedOutput;
    protected static final String TEST_DB_URL = "jdbc:mysql://localhost:3306/orthanc_db";
    protected static final String DB_USER = "root";
    protected static final String DB_PASS = "";
    
    /**
     * Initialize test database connection and capture system output before each test.
     */
    public void setUp() {
        try {
            db = new Database();
            // Capture stdout for assertion verification
            capturedOutput = new ByteArrayOutputStream();
            originalOut = System.out;
            System.setOut(new PrintStream(capturedOutput));
            System.out.println("[TEST] Database connection initialized");
        } catch (Exception e) {
            System.err.println("[TEST SETUP ERROR] Failed to initialize DB: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get captured output from the test.
     */
    protected String getCapturedOutput() {
        System.out.flush();
        return capturedOutput.toString();
    }
    
    /**
     * Reset output capture and restore real stdout for test result printing.
     */
    protected void flushOutput() {
        try {
            System.out.flush();
            System.setOut(originalOut);
            System.out.print(capturedOutput.toString());
            capturedOutput.reset();
            capturedOutput = new ByteArrayOutputStream();
            System.setOut(new PrintStream(capturedOutput));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Clean up database connection after each test.
     */
    public void tearDown() {
        try {
            if (db != null) {
                System.out.println("[TEST] Database connection closed");
            }
        } catch (Exception e) {
            System.err.println("[TEST TEARDOWN ERROR] " + e.getMessage());
        }
    }
    
    /**
     * Assert that a condition is true, print test result.
     */
    protected void assertTrue(String testName, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + testName);
        } else {
            System.err.println("[FAIL] " + testName);
            throw new AssertionError("Assertion failed: " + testName);
        }
    }
    
    /**
     * Assert that two objects are equal.
     */
    protected void assertEquals(String testName, Object expected, Object actual) {
        if ((expected == null && actual == null) || 
            (expected != null && expected.equals(actual))) {
            System.out.println("[PASS] " + testName);
        } else {
            System.err.println("[FAIL] " + testName);
            System.err.println("  Expected: " + expected);
            System.err.println("  Actual:   " + actual);
            throw new AssertionError("Assertion failed: " + testName);
        }
    }
    
    /**
     * Assert that a string contains a substring.
     */
    protected void assertContains(String testName, String haystack, String needle) {
        if (haystack != null && haystack.contains(needle)) {
            System.out.println("[PASS] " + testName);
        } else {
            System.err.println("[FAIL] " + testName);
            System.err.println("  Expected substring: " + needle);
            System.err.println("  In string: " + haystack);
            throw new AssertionError("Assertion failed: " + testName);
        }
    }
    
    /**
     * Execute a SELECT query and return number of rows.
     */
    protected int queryRowCount(String sql) throws Exception {
        Connection conn = DriverManager.getConnection(TEST_DB_URL, DB_USER, DB_PASS);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        int count = 0;
        while (rs.next()) {
            count++;
        }
        rs.close();
        stmt.close();
        conn.close();
        return count;
    }
    
    /**
     * Print formatted test header.
     */
    protected void printTestHeader(String testClassName) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("RUNNING TEST CLASS: " + testClassName);
        System.out.println("=".repeat(70));
    }
    
    /**
     * Print formatted test footer with summary.
     */
    protected void printTestFooter(int totalTests, int passed) {
        System.out.println("=".repeat(70));
        System.out.println("TEST SUMMARY: " + passed + "/" + totalTests + " PASSED");
        System.out.println("=".repeat(70) + "\n");
    }
}