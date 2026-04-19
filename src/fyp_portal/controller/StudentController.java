package fyp_portal.controller;

import fyp_portal.database.Database;
import java.io.File;
import java.util.List;
import java.util.Map;

public class StudentController {
    private final Database db = new Database();

    private boolean hasColumn(String tableName, String columnName) {
        String sql = "SELECT COUNT(*) AS c FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";
        List<Map<String, Object>> rows = db.executeQuery(sql, tableName, columnName);
        if (rows.isEmpty()) {
            return false;
        }

        Object c = rows.get(0).get("c");
        return (c instanceof Number) && ((Number) c).intValue() > 0;
    }

    public Integer getGroupIdForStudent(String userId) {
        String sql = "SELECT group_id FROM Users WHERE user_id = ? AND role = 'STUDENT'";
        List<Map<String, Object>> rows = db.executeQuery(sql, userId);
        if (rows.isEmpty() || rows.get(0).get("group_id") == null) {
            return null;
        }

        Object gid = rows.get(0).get("group_id");
        if (gid instanceof Number) {
            return ((Number) gid).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(gid));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Integer getProjectIdForGroup(int groupId) {
        String sql = "SELECT project_id FROM Projects WHERE group_id = ? LIMIT 1";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId);
        if (rows.isEmpty() || rows.get(0).get("project_id") == null) {
            return null;
        }
        Object pid = rows.get(0).get("project_id");
        return (pid instanceof Number) ? ((Number) pid).intValue() : Integer.parseInt(String.valueOf(pid));
    }

    public int formGroup(String studentId, List<String> teammateIds) {
        for (String id : teammateIds) {
            id = id.trim();
            if (id.isEmpty()) {
                continue;
            }
            String checkSql = "SELECT name FROM Users WHERE user_id = ? AND role = 'STUDENT'";
            List<Map<String, Object>> user = db.executeQuery(checkSql, id);
            if (user.isEmpty()) {
                System.out.println("Error: Student ID " + id + " not found.");
                return -1;
            }
        }
        
        String insertGroupSql = "INSERT INTO Groups (supervisor_id) VALUES (NULL)";
        int groupId = db.executeInsert(insertGroupSql);

        if (groupId != -1) {
            String updateStudentSql = "UPDATE Users SET group_id = ? WHERE user_id = ?";
            for (String id : teammateIds) {
                db.executeUpdate(updateStudentSql, groupId, id);
            }
            db.executeUpdate(updateStudentSql, groupId, studentId);
            System.out.println("Success! Group formed with ID: " + groupId);
        }
        return groupId;
    }

    public void searchProjects(String keyword) {
        String sql = "SELECT * FROM Projects WHERE title LIKE ? OR supervisor_id LIKE ?";
        List<Map<String, Object>> results = db.executeQuery(sql, "%" + keyword + "%", "%" + keyword + "%");

        if (results.isEmpty()) {
            System.out.println("No matching past projects found.");
        } else {
            System.out.println("\n--- Search Results ---");
            for (Map<String, Object> row : results) {
                System.out.println("Project ID: " + row.get("project_id") + " | Title: " + row.get("title"));
            }
        }
    }

    public void sendSupervisionRequest(int groupId, String supervisorId) {
        String sql = "INSERT INTO SupervisionRequests (group_id, supervisor_id, status) VALUES (?, ?, 'PENDING')";
        int result = db.executeUpdate(sql, groupId, supervisorId);
        if (result != -1) {
            System.out.println("Request sent to " + supervisorId + ".");
        } else {
            System.out.println("Failed to send request.");
        }
    }

    public void uploadDocument(int groupId, String title, String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Error: File not found at " + filePath);
            return;
        }

        String sql = "INSERT INTO documents (group_id, title, file_path) VALUES (?, ?, ?)";
        int docId = db.executeInsert(sql, groupId, title, filePath);
        
        if (docId != -1) {
            System.out.println("Document '" + title + "' uploaded successfully. Doc ID: " + docId);
        } else {
            System.out.println("Error: Failed to upload document.");
        }
    }

    public void viewProjectDetails(int groupId) {
        String sql = "SELECT p.title, p.supervisor_id, d.due_date " +
                     "FROM projects p " +
                     "LEFT JOIN deadlines d ON p.group_id = d.group_id AND p.supervisor_id = d.supervisor_id " +
                     "WHERE p.group_id = ?";
        List<Map<String, Object>> results = db.executeQuery(sql, groupId);

        if (results.isEmpty()) {
            System.out.println("No project assigned to your group yet.");
        } else {
            Map<String, Object> proj = results.get(0);
            System.out.println("\n--- Project Details ---");
            System.out.println("Title: " + proj.get("title"));
            System.out.println("Supervisor Name: " + proj.get("supervisor_id"));
            Object deadline = proj.get("due_date");
            System.out.println("Deadline: " + (deadline != null ? deadline.toString() : "None"));
        }
    }

    public void viewDocumentFeedback(int groupId) {
        String sql = "SELECT doc_id, title, upload_date, supervisor_feedback FROM documents WHERE group_id = ?";
        List<Map<String, Object>> results = db.executeQuery(sql, groupId);

        if (results.isEmpty()) {
            System.out.println("No documents uploaded yet.");
            return;
        }

        System.out.println("Doc ID | Title       | Uploaded         | Feedback");
        for (Map<String, Object> row : results) {
            int docId = (int) row.get("doc_id");
            String title = (String) row.get("title");
            String uploaded = row.get("upload_date").toString();
            String feedback = (String) row.get("supervisor_feedback");

            System.out.printf("%-6d | %-11s | %-16s | %s\n", docId, title, uploaded, (feedback != null ? "\"" + feedback + "\"" : "No feedback yet"));
        }
    }

    public void viewMyDeadlines(int groupId) {
        String sql = "SELECT title, due_date FROM deadlines WHERE group_id = ? ORDER BY due_date ASC";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId);
        if (rows.isEmpty()) {
            System.out.println("No deadlines assigned yet.");
            return;
        }

        System.out.println("\n--- Deadlines ---");
        for (Map<String, Object> row : rows) {
            System.out.println("- " + row.get("title") + " | Due: " + row.get("due_date"));
        }
    }

    public void viewAnnouncements() {
        String idCol = hasColumn("announcements", "ann_id") ? "ann_id" : "announcement_id";
        String byCol = hasColumn("announcements", "posted_by") ? "posted_by" : "coordinator_id";
        String sql = "SELECT " + idCol + " AS id, message, " + byCol + " AS posted_by, created_at " +
            "FROM announcements ORDER BY created_at DESC";
        List<Map<String, Object>> rows = db.executeQuery(sql);
        if (rows.isEmpty()) {
            System.out.println("No announcements available.");
            return;
        }

        System.out.println("\n--- Announcements ---");
        for (Map<String, Object> row : rows) {
            System.out.printf("[#%s] %s\nBy: %s | At: %s\n\n",
                    row.get("id"),
                    row.get("message"),
                    row.get("posted_by"),
                    row.get("created_at"));
        }
    }

    public void addProjectComment(String userId, int groupId, String commentText) {
        Integer projectId = getProjectIdForGroup(groupId);
        if (projectId == null) {
            System.out.println("No project found for this group.");
            return;
        }

        if (commentText == null || commentText.trim().isEmpty()) {
            System.out.println("Comment cannot be empty.");
            return;
        }

        String sql = "INSERT INTO comments (project_id, user_id, comment_text) VALUES (?, ?, ?)";
        int result = db.executeInsert(sql, projectId, userId, commentText.trim());
        if (result != -1) {
            System.out.println("Comment posted.");
        } else {
            System.out.println("Failed to post comment.");
        }
    }

    public void viewProjectComments(int groupId) {
        Integer projectId = getProjectIdForGroup(groupId);
        if (projectId == null) {
            System.out.println("No project found for this group.");
            return;
        }

        String sql = "SELECT c.comment_id, c.comment_text, c.created_at, u.name " +
                "FROM comments c JOIN users u ON c.user_id = u.user_id " +
                "WHERE c.project_id = ? ORDER BY c.created_at ASC";
        List<Map<String, Object>> rows = db.executeQuery(sql, projectId);
        if (rows.isEmpty()) {
            System.out.println("No comments yet on this project.");
            return;
        }

        System.out.println("\n--- Project Discussion ---");
        for (Map<String, Object> row : rows) {
            System.out.printf("[%s] %s: %s\n",
                    row.get("created_at"),
                    row.get("name"),
                    row.get("comment_text"));
        }
    }
}
