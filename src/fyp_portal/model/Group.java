package fyp_portal.model;

/**
 * Represents an FYP Group.
 */
public class Group {
    private int groupId;
    private String supervisorId;

    public Group(int groupId, String supervisorId) {
        this.groupId = groupId;
        this.supervisorId = supervisorId;
    }

    public int getGroupId() {
        return groupId;
    }

    public String getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(String supervisorId) {
        this.supervisorId = supervisorId;
    }

    @Override
    public String toString() {
        return "Group ID: " + groupId
                + (supervisorId != null ? " | Supervisor: " + supervisorId : " | No Supervisor Assigned");
    }
}
