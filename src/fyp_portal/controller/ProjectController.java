package fyp_portal.controller;

import fyp_portal.database.Database;
import fyp_portal.model.Project;
import java.util.List;
import java.util.Map;
import java.io.File;

/**
 * Controller for managing FYP projects and groups.
 */
public class ProjectController {
    private final Database db = new Database();

    /**
     * Searches for past FYP projects based on keywords.
     * 
     * @param keyword The search term
     */
    public void searchPastFYPs(String keyword) {
        System.out.println("Searching for: " + keyword);
        String sql = "SELECT * FROM Projects WHERE title LIKE ? OR supervisor_id LIKE ?";
        List<Map<String, Object>> results = db.executeQuery(sql, "%" + keyword + "%", "%" + keyword + "%");

        if (results.isEmpty()) {
            System.out.println("No matching past projects found.");
        } else {
            System.out.println("\n--- Search Results ---");
            for (Map<String, Object> row : results) {
                Project p = new Project(
                        (int) row.get("project_id"),
                        (String) row.get("title"),
                        (Integer) row.get("group_id"),
                        (String) row.get("supervisor_id"),
                        null // Deadline not critical for search browsing
                );
                System.out.println(p);
            }
        }
    }

    /**
     * Forms a project group with the given students.
     * 
     * @param studentIds List of user IDs
     * @return Generated Group ID
     */
    public int formProjectGroup(List<String> studentIds) {
        System.out.println("\nValidating students...");

        // 1. Validate teammate IDs exist
        for (String id : studentIds) {
            String checkSql = "SELECT name FROM Users WHERE user_id = ? AND role = 'STUDENT'";
            List<Map<String, Object>> user = db.executeQuery(checkSql, id);
            if (user.isEmpty()) {
                System.out.println("Error: Student ID " + id + " not found.");
                return -1;
            }
        }

        // 2. Generate Group (Schema handles unique ID via AUTO_INCREMENT)
        String insertGroupSql = "INSERT INTO Groups (supervisor_id) VALUES (NULL)";
        int groupId = db.executeInsert(insertGroupSql);

        if (groupId != -1) {
            // 3. Update students with the new Group ID
            String updateStudentSql = "UPDATE Users SET group_id = ? WHERE user_id = ?";
            for (String id : studentIds) {
                db.executeUpdate(updateStudentSql, groupId, id);
            }
            System.out.println("Success! Group formed with ID: " + groupId);
            System.out.println("Teammates: " + String.join(", ", studentIds));
        } else {
            System.out.println("Error: Failed to create group.");
        }

        return groupId;
    }

    /**
     * Retrieves details for a specific project.
     */
    public Map<String, Object> getProjectDetails(int projectId) {
        String sql = "SELECT * FROM Projects WHERE project_id = ?";
        List<Map<String, Object>> results = db.executeQuery(sql, projectId);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Uploads a document (Folder storage handled separately).
     */
    public void uploadDocument(int projectId, File file) {
        System.out.println("Uploading " + file.getName() + " to project " + projectId + "...");
        // This feature belongs to a future sprint (Sprint 2).
        System.out.println("Note: File storage persistence scheduled for Sprint 2.");
    }

    /**
     * Sends a supervision request to a supervisor.
     */
    public void sendSupervisionRequest(int groupId, String supervisorId) {
        String sql = "INSERT INTO SupervisionRequests (group_id, supervisor_id, status) VALUES (?, ?, 'PENDING')";
        int result = db.executeUpdate(sql, groupId, supervisorId);
        if (result != -1) {
            System.out.println("Request sent to " + supervisorId + ".");
        } else {
            System.out.println("Failed to send request.");
        }
    }
}
