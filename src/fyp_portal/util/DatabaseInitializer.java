package fyp_portal.util;

import fyp_portal.database.Database;

public class DatabaseInitializer {
    public static void initialize() {
        Database db = new Database();
        System.out.println("Initializing Database Tables...");

        try {
            // 1. documents table
            db.executeUpdate("CREATE TABLE IF NOT EXISTS documents (" +
                    "doc_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "group_id VARCHAR(20), " +
                    "title VARCHAR(100), " +
                    "file_path VARCHAR(255), " +
                    "upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "supervisor_feedback TEXT DEFAULT NULL)");

            // 2. supervisor_availability
            db.executeUpdate("CREATE TABLE IF NOT EXISTS supervisor_availability (" +
                    "supervisor_id VARCHAR(20) PRIMARY KEY, " +
                    "max_slots INT, " +
                    "current_slots INT DEFAULT 0)");

            // 3. deadlines table
            db.executeUpdate("CREATE TABLE IF NOT EXISTS deadlines (" +
                    "deadline_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "supervisor_id VARCHAR(20), " +
                    "group_id VARCHAR(20), " +
                    "title VARCHAR(100), " +
                    "due_date DATE)");

            // 4. announcements table
            db.executeUpdate("CREATE TABLE IF NOT EXISTS announcements (" +
                    "announcement_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "coordinator_id VARCHAR(20), " +
                    "message TEXT, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            // 5. comments table for sprint 3 discussion flow
            db.executeUpdate("CREATE TABLE IF NOT EXISTS comments (" +
                    "comment_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "project_id INT NOT NULL, " +
                    "user_id VARCHAR(50) NOT NULL, " +
                    "comment_text TEXT NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            System.out.println("Database initialization complete!");
        } catch (Exception e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }
}
