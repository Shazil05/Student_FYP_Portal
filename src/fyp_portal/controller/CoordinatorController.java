package fyp_portal.controller;

import fyp_portal.database.Database;
import java.util.List;
import java.util.Map;

public class CoordinatorController {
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

    public void viewAllGroups() {
        System.out.println("-------------------------------------------------------");
        System.out.println("Group ID | Members          | Supervisor | Project");
        System.out.println("-------------------------------------------------------");
        
        String sql = "SELECT g.group_id, " +
                     "(SELECT GROUP_CONCAT(user_id SEPARATOR ', ') FROM users WHERE group_id = g.group_id AND role='STUDENT') AS members, " +
                     "s.name AS supervisor_name, " +
                     "p.title AS project_title " +
                     "FROM groups g " +
                     "LEFT JOIN users s ON g.supervisor_id = s.user_id AND s.role = 'SUPERVISOR' " +
                     "LEFT JOIN projects p ON g.group_id = p.group_id";

        List<Map<String, Object>> results = db.executeQuery(sql);
        
        for (Map<String, Object> row : results) {
            String groupId = String.valueOf(row.get("group_id"));
            String members = (String) row.get("members");
            String supervisor = (String) row.get("supervisor_name");
            String project = (String) row.get("project_title");

            if (supervisor == null) supervisor = "None";
            if (project == null) project = "None";
            if (members == null) members = "None";

            System.out.printf("%-8s | %-16s | %-10s | %s\n", groupId, members, supervisor, project);
        }
        System.out.println("-------------------------------------------------------");
    }

    public void viewSupervisorAvailability() {
        System.out.println("Supervisor ID | Name         | Max Slots | Current Slots");
        
        String sql = "SELECT s.user_id, s.name, sa.max_slots, sa.current_slots " +
                     "FROM users s " +
                     "JOIN supervisor_availability sa ON s.user_id = sa.supervisor_id " +
                     "WHERE s.role = 'SUPERVISOR'";

        List<Map<String, Object>> results = db.executeQuery(sql);
        
        for (Map<String, Object> row : results) {
            String supervisorId = (String) row.get("user_id");
            String name = (String) row.get("name");
            int maxSlots = (int) row.get("max_slots");
            int currentSlots = (int) row.get("current_slots");

            System.out.printf("%-13s | %-12s | %-9d | %d\n", supervisorId, name, maxSlots, currentSlots);
        }
    }

    public void broadcastAnnouncement(String coordinatorId, String message) {
        // supports both schema variants from different team versions
        String sqlA = "INSERT INTO announcements (posted_by, message) VALUES (?, ?)";
        int result = db.executeUpdate(sqlA, coordinatorId, message);
        if (result == -1) {
            String sqlB = "INSERT INTO announcements (coordinator_id, message) VALUES (?, ?)";
            result = db.executeUpdate(sqlB, coordinatorId, message);
        }

        System.out.println(result != -1 ? "Announcement broadcast successfully." : "Failed to broadcast announcement.");
    }

    public void viewAllAnnouncements() {
        String idCol = hasColumn("announcements", "ann_id") ? "ann_id" : "announcement_id";
        String byCol = hasColumn("announcements", "posted_by") ? "posted_by" : "coordinator_id";
        String sql = "SELECT " + idCol + " AS id, message, " + byCol + " AS posted_by, created_at " +
            "FROM announcements ORDER BY created_at DESC";
        List<Map<String, Object>> rows = db.executeQuery(sql);
        if (rows.isEmpty()) {
            System.out.println("No announcements found.");
            return;
        }

        System.out.println("\n--- Announcement Log ---");
        for (Map<String, Object> row : rows) {
            System.out.printf("[#%s] %s\nBy: %s | At: %s\n\n",
                    row.get("id"), row.get("message"), row.get("posted_by"), row.get("created_at"));
        }
    }

    public void listAllUsers() {
        String sql = "SELECT user_id, name, role, email, group_id FROM users ORDER BY role, user_id";
        List<Map<String, Object>> rows = db.executeQuery(sql);
        if (rows.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        System.out.println("\nUser ID      | Name                 | Role         | Group | Email");
        System.out.println("--------------------------------------------------------------------------");
        for (Map<String, Object> row : rows) {
            Object gid = row.get("group_id");
            System.out.printf("%-12s | %-20s | %-12s | %-5s | %s\n",
                    row.get("user_id"),
                    row.get("name"),
                    row.get("role"),
                    gid == null ? "-" : gid,
                    row.get("email"));
        }
    }

    public void createUser(String userId, String password, String name, String email, String role) {
        String roleUpper = role == null ? "" : role.trim().toUpperCase();
        if (!("STUDENT".equals(roleUpper) || "SUPERVISOR".equals(roleUpper) || "COORDINATOR".equals(roleUpper))) {
            System.out.println("Invalid role. Allowed: STUDENT, SUPERVISOR, COORDINATOR.");
            return;
        }

        String checkSql = "SELECT user_id FROM users WHERE user_id = ?";
        if (!db.executeQuery(checkSql, userId).isEmpty()) {
            System.out.println("User ID already exists.");
            return;
        }

        String insertSql = "INSERT INTO users (user_id, password, name, email, role) VALUES (?, ?, ?, ?, ?)";
        int result = db.executeUpdate(insertSql, userId.trim(), password, name.trim(), email.trim(), roleUpper);
        System.out.println(result != -1 ? "User created successfully." : "Failed to create user.");
    }

    public void resetUserPassword(String userId, String newPassword) {
        String updateSql = "UPDATE users SET password = ? WHERE user_id = ?";
        int rows = db.executeUpdate(updateSql, newPassword, userId);
        if (rows > 0) {
            System.out.println("Password reset successful.");
        } else {
            System.out.println("User not found or password unchanged.");
        }
    }
}
