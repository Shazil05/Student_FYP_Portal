package fyp_portal.controller;

import fyp_portal.database.Database;
import java.util.List;
import java.util.Map;

public class SupervisorController {
    private final Database db = new Database();

    public Integer getProjectIdForGroup(int groupId) {
        String sql = "SELECT project_id FROM Projects WHERE group_id = ? LIMIT 1";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId);
        if (rows.isEmpty() || rows.get(0).get("project_id") == null) {
            return null;
        }

        Object pid = rows.get(0).get("project_id");
        return (pid instanceof Number) ? ((Number) pid).intValue() : Integer.parseInt(String.valueOf(pid));
    }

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

    public void trackPerformance(int groupId, String supervisorId) {
        String accessSql = "SELECT group_id FROM groups WHERE group_id = ? AND supervisor_id = ?";
        List<Map<String, Object>> accessRows = db.executeQuery(accessSql, groupId, supervisorId);
        if (accessRows.isEmpty()) {
            System.out.println("You are not assigned to this group.");
            return;
        }

        String metricsSql = "SELECT " +
                "(SELECT COUNT(*) FROM users WHERE group_id = ? AND role = 'STUDENT') AS member_count, " +
                "(SELECT COUNT(*) FROM documents WHERE group_id = ?) AS doc_count, " +
                "(SELECT COUNT(*) FROM documents WHERE group_id = ? AND supervisor_feedback IS NOT NULL AND supervisor_feedback <> '') AS feedback_count, " +
                "(SELECT COUNT(*) FROM deadlines WHERE group_id = ?) AS deadline_count";
        List<Map<String, Object>> metricsRows = db.executeQuery(metricsSql, groupId, groupId, groupId, groupId);
        Map<String, Object> m = metricsRows.get(0);

        String latestDocSql = "SELECT title, upload_date FROM documents WHERE group_id = ? ORDER BY upload_date DESC LIMIT 1";
        List<Map<String, Object>> latestRows = db.executeQuery(latestDocSql, groupId);

        System.out.println("\n--- Group Performance Snapshot ---");
        System.out.println("Group ID: " + groupId);
        System.out.println("Members: " + m.get("member_count"));
        System.out.println("Documents uploaded: " + m.get("doc_count"));
        System.out.println("Documents reviewed: " + m.get("feedback_count"));
        System.out.println("Deadlines assigned: " + m.get("deadline_count"));

        if (!latestRows.isEmpty()) {
            System.out.println("Latest submission: " + latestRows.get(0).get("title") + " at " + latestRows.get(0).get("upload_date"));
        } else {
            System.out.println("Latest submission: none");
        }
    }

    public void viewGroupDocuments(String supervisorId, int groupId) {
        String accessSql = "SELECT group_id FROM groups WHERE group_id = ? AND supervisor_id = ?";
        List<Map<String, Object>> accessRows = db.executeQuery(accessSql, groupId, supervisorId);
        if (accessRows.isEmpty()) {
            System.out.println("You are not assigned to this group.");
            return;
        }

        String sql = "SELECT doc_id, title, upload_date, supervisor_feedback FROM documents WHERE group_id = ? ORDER BY upload_date DESC";
        List<Map<String, Object>> docs = db.executeQuery(sql, groupId);
        if (docs.isEmpty()) {
            System.out.println("No documents found for this group.");
            return;
        }

        System.out.println("\nDoc ID | Title                 | Upload Date          | Feedback");
        System.out.println("--------------------------------------------------------------------------");
        for (Map<String, Object> row : docs) {
            Object fb = row.get("supervisor_feedback");
            String feedback = (fb == null || String.valueOf(fb).trim().isEmpty()) ? "No feedback yet" : String.valueOf(fb);
            System.out.printf("%-6s | %-21s | %-20s | %s\n",
                    row.get("doc_id"),
                    String.valueOf(row.get("title")),
                    String.valueOf(row.get("upload_date")),
                    feedback);
        }
    }

    public void addProjectComment(String supervisorId, int groupId, String commentText) {
        Integer projectId = getProjectIdForGroup(groupId);
        if (projectId == null) {
            System.out.println("No project found for this group.");
            return;
        }

        String accessSql = "SELECT group_id FROM groups WHERE group_id = ? AND supervisor_id = ?";
        List<Map<String, Object>> accessRows = db.executeQuery(accessSql, groupId, supervisorId);
        if (accessRows.isEmpty()) {
            System.out.println("You are not assigned to this group.");
            return;
        }

        if (commentText == null || commentText.trim().isEmpty()) {
            System.out.println("Comment cannot be empty.");
            return;
        }

        String sql = "INSERT INTO comments (project_id, user_id, comment_text) VALUES (?, ?, ?)";
        int result = db.executeInsert(sql, projectId, supervisorId, commentText.trim());
        if (result != -1) {
            System.out.println("Comment posted.");
        } else {
            System.out.println("Failed to post comment.");
        }
    }

    public void viewProjectComments(int groupId, String supervisorId) {
        String accessSql = "SELECT group_id FROM groups WHERE group_id = ? AND supervisor_id = ?";
        List<Map<String, Object>> accessRows = db.executeQuery(accessSql, groupId, supervisorId);
        if (accessRows.isEmpty()) {
            System.out.println("You are not assigned to this group.");
            return;
        }

        Integer projectId = getProjectIdForGroup(groupId);
        if (projectId == null) {
            System.out.println("No project found for this group.");
            return;
        }

        String sql = "SELECT c.comment_text, c.created_at, u.name " +
                "FROM comments c JOIN users u ON c.user_id = u.user_id " +
                "WHERE c.project_id = ? ORDER BY c.created_at ASC";
        List<Map<String, Object>> rows = db.executeQuery(sql, projectId);
        if (rows.isEmpty()) {
            System.out.println("No comments yet on this project.");
            return;
        }

        System.out.println("\n--- Project Discussion ---");
        for (Map<String, Object> row : rows) {
            System.out.printf("[%s] %s: %s\n", row.get("created_at"), row.get("name"), row.get("comment_text"));
        }
    }
}
