package fyp_portal.controller;

import fyp_portal.database.Database;
import java.util.List;
import java.util.Map;

public class SupervisorController {
    private final Database db = new Database();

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

    public void acceptRejectSupervisionRequest(int requestId, String decision) {
        String checkSql = "SELECT group_id FROM SupervisionRequests WHERE req_id = ?";
        List<Map<String, Object>> req = db.executeQuery(checkSql, requestId);

        if (req.isEmpty()) {
            System.out.println("Error: Request ID " + requestId + " not found.");
            return;
        }

        int groupId = (int) req.get(0).get("group_id");

        if (decision.equalsIgnoreCase("ACCEPTED")) {
            String supervisorIdSql = "SELECT supervisor_id FROM SupervisionRequests WHERE req_id = ?";
            String supId = (String) db.executeQuery(supervisorIdSql, requestId).get(0).get("supervisor_id");
            
            String slotCheckSql = "SELECT max_slots, current_slots FROM supervisor_availability WHERE supervisor_id = ?";
            List<Map<String, Object>> slotResults = db.executeQuery(slotCheckSql, supId);
            if (!slotResults.isEmpty()) {
                int maxSlots = (int) slotResults.get(0).get("max_slots");
                int currentSlots = (int) slotResults.get(0).get("current_slots");
                if (currentSlots >= maxSlots) {
                    System.out.println("Slot limit reached. Cannot accept more groups.");
                    return;
                }
                db.executeUpdate("UPDATE supervisor_availability SET current_slots = current_slots + 1 WHERE supervisor_id = ?", supId);
            }
        }

        String updateSql = "UPDATE SupervisionRequests SET status = ? WHERE req_id = ?";
        int result = db.executeUpdate(updateSql, decision.toUpperCase(), requestId);

        if (result != -1) {
            System.out.println("Request " + requestId + " has been " + decision + ".");
            if (decision.equalsIgnoreCase("ACCEPTED")) {
                String supervisorIdSql = "SELECT supervisor_id FROM SupervisionRequests WHERE req_id = ?";
                String supId = (String) db.executeQuery(supervisorIdSql, requestId).get(0).get("supervisor_id");

                db.executeUpdate("UPDATE Groups SET supervisor_id = ? WHERE group_id = ?", supId, groupId);
                db.executeUpdate("UPDATE Projects SET supervisor_id = ? WHERE group_id = ?", supId, groupId);
            }
        }
    }

    public void postAvailability(String supervisorId, int maxSlots) {
        String sql = "INSERT INTO supervisor_availability (supervisor_id, max_slots, current_slots) " +
                     "VALUES (?, ?, 0) ON DUPLICATE KEY UPDATE max_slots = ?";
        db.executeUpdate(sql, supervisorId, maxSlots, maxSlots);
        System.out.println("Availability updated. You can now accept up to " + maxSlots + " student groups.");
    }

    public void addFeedback(int docId, String feedbackText) {
        String sql = "UPDATE documents SET supervisor_feedback = ? WHERE doc_id = ?";
        int result = db.executeUpdate(sql, feedbackText, docId);
        if (result != -1) {
            System.out.println("Feedback saved for document " + docId + ".");
        } else {
            System.out.println("Failed to save feedback.");
        }
    }

    public void setDeadline(String supervisorId, String groupId, String title, String dueDate) {
        String sql = "INSERT INTO deadlines (supervisor_id, group_id, title, due_date) VALUES (?, ?, ?, ?)";
        int result = db.executeInsert(sql, supervisorId, groupId, title, dueDate);
        if (result != -1) {
            System.out.println("Deadline '" + title + "' set for Group " + groupId + " due " + dueDate + ".");
        } else {
            System.out.println("Failed to set deadline.");
        }
    }
}
