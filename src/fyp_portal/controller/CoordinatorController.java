package fyp_portal.controller;

import fyp_portal.database.Database;
import java.util.List;
import java.util.Map;

public class CoordinatorController {
    private final Database db = new Database();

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
        String sql = "INSERT INTO Announcements (posted_by, message) VALUES (?, ?)";
        int result = db.executeUpdate(sql, coordinatorId, message);
        if (result != -1) {
            System.out.println("Announcement broadcast successfully.");
        } else {
            System.out.println("Failed to broadcast announcement.");
        }
    }
}
