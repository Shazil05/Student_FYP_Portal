package fyp_portal.model;

import java.util.Date;

/**
 * Represents an FYP Project.
 */
public class Project {
    private int projectId;
    private String title;
    private Integer groupId;
    private String supervisorId;
    private Date deadline;

    public Project(int projectId, String title, Integer groupId, String supervisorId, Date deadline) {
        this.projectId = projectId;
        this.title = title;
        this.groupId = groupId;
        this.supervisorId = supervisorId;
        this.deadline = deadline;
    }

    public int getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public String getSupervisorId() {
        return supervisorId;
    }

    public Date getDeadline() {
        return deadline;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s (Gov: %s | Group: %s)",
                projectId, title,
                (supervisorId != null ? supervisorId : "N/A"),
                (groupId != null ? groupId : "None"));
    }
}
