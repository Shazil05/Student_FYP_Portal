package fyp_portal.controller;

import fyp_portal.database.Database;
import java.io.File;
import java.util.List;
import java.util.Map;

public class StudentController {
    private final Database db = new Database();

    public int formGroup(String studentId, List<String> teammateIds) {
        for (String id : teammateIds) {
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
}
