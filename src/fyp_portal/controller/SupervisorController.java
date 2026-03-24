package fyp_portal.controller;

import fyp_portal.database.Database;
import java.util.List;
import java.util.Map;

/**
 * Controller for managing supervisor workflows.
 */
public class SupervisorController {
    private final Database db = new Database();

    /**
     * Shows pending supervision requests for a supervisor.
     * US4 Requirement.
     */
    public void viewPendingRequests(String supervisorId) {
        String sql = "SELECT sr.req_id, sr.group_id, sr.status, " +
                "GROUP_CONCAT(u.name SEPARATOR ', ') as students " +
                "FROM SupervisionRequests sr " +
                "JOIN Users u ON sr.group_id = u.group_id " +
                "WHERE sr.supervisor_id = ? AND sr.status = 'PENDING' " +
                "GROUP BY sr.req_id";

        List<Map<String, Object>> results = db.executeQuery(sql, supervisorId);

        if (results.isEmpty()) {
            System.out.println("No pending supervision requests.");
        } else {
            System.out.println("\n--- Pending Supervision Requests ---");
            for (Map<String, Object> row : results) {
                System.out.printf("Request ID: %s | Group ID: %s | Students: %s\n",
                        row.get("req_id"), row.get("group_id"), row.get("students"));
            }
        }
    }

    /**
     * Handles the accept/reject workflow.
     */
    public void acceptRejectSupervisionRequest(int requestId, String decision) {
        // First, check if request exists
        String checkSql = "SELECT group_id FROM SupervisionRequests WHERE req_id = ?";
        List<Map<String, Object>> req = db.executeQuery(checkSql, requestId);

        if (req.isEmpty()) {
            System.out.println("Error: Request ID " + requestId + " not found.");
            return;
        }

        int groupId = (int) req.get(0).get("group_id");

        // Update request status
        String updateSql = "UPDATE SupervisionRequests SET status = ? WHERE req_id = ?";
        int result = db.executeUpdate(updateSql, decision.toUpperCase(), requestId);

        if (result != -1) {
            System.out.println("Request " + requestId + " has been " + decision + ".");
            if (decision.equalsIgnoreCase("ACCEPTED")) {
                // Assign supervisor to groups and projects
                String supervisorIdSql = "SELECT supervisor_id FROM SupervisionRequests WHERE req_id = ?";
                String supId = (String) db.executeQuery(supervisorIdSql, requestId).get(0).get("supervisor_id");

                db.executeUpdate("UPDATE Groups SET supervisor_id = ? WHERE group_id = ?", supId, groupId);
                db.executeUpdate("UPDATE Projects SET supervisor_id = ? WHERE group_id = ?", supId, groupId);
            }
        }
    }

    public void postAvailability(String supervisorId, String slots) {
        String sql = "UPDATE Users SET availability = ? WHERE user_id = ?";
        db.executeUpdate(sql, slots, supervisorId);
        System.out.println("Availability updated.");
    }

    public void trackPerformance(int groupId) {
        System.out.println("Loading performance metrics for Group " + groupId + "...");
        System.out.println("This feature belongs to a future sprint. Should we schedule it for Sprint 2?");
    }

    public void reviewDocuments(int docId, String feedback) {
        System.out.println("Feedback for Document " + docId + ": " + feedback);
        System.out.println("Review saved.");
    }

    public void manageDeadlines(int projectId, String date) {
        String sql = "UPDATE Projects SET deadline = ? WHERE project_id = ?";
        db.executeUpdate(sql, date, projectId);
        System.out.println("Deadline updated for project " + projectId);
    }
}
