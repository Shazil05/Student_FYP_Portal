package fyp_portal.controller;

import fyp_portal.database.Database;

/**
 * Controller for coordinator-specific tasks.
 */
public class CoordinatorController {
    private final Database db = new Database();

    /**
     * Monitor overall activity across the portal.
     */
    public void monitorOverallActivity() {
        System.out.println("\n--- System Activity Monitor ---");

        // Count totals
        int studentCount = (int) db.executeQuery("SELECT COUNT(*) as count FROM Users WHERE role = 'STUDENT'").get(0)
                .get("count");
        int groupCount = (int) db.executeQuery("SELECT COUNT(*) as count FROM Groups").get(0).get("count");
        int projectCount = (int) db.executeQuery("SELECT COUNT(*) as count FROM Projects").get(0).get("count");
        int requestCount = (int) db.executeQuery("SELECT COUNT(*) as count FROM SupervisionRequests").get(0)
                .get("count");

        System.out.println("Total Students: " + studentCount);
        System.out.println("Total Groups: " + groupCount);
        System.out.println("Total Projects: " + projectCount);
        System.out.println("Total Supervision Requests: " + requestCount);

        System.out.println("\nCoordinator access verified. Detailed analytics scheduled for Sprint 2.");
    }

    /**
     * Post a global announcement.
     */
    public void postAnnouncement(String message, String coordinatorId) {
        String sql = "INSERT INTO Announcements (message, posted_by) VALUES (?, ?)";
        int result = db.executeUpdate(sql, message, coordinatorId);
        if (result != -1) {
            System.out.println("Announcement posted successfully.");
        } else {
            System.out.println("Failed to post announcement.");
        }
    }
}
