package fyp_portal.model;

/**
 * Represents a Student in the Student FYP Portal system.
 */
public class Student extends User {
    private Integer groupId;

    public Student(String userId, String name, String email, Integer groupId) {
        super(userId, name, email, "STUDENT");
        this.groupId = groupId;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    @Override
    public void displayDashboard() {
        System.out.println("\nWelcome to Student Dashboard, " + name + "!");
        if (groupId != null && groupId > 0) {
            System.out.println("Current Group ID: " + groupId);
        } else {
            System.out.println("Status: Individual (No Group Formed)");
        }
    }
}
