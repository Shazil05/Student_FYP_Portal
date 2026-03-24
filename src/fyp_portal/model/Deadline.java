package fyp_portal.model;

import java.sql.Date;

public class Deadline {
    private int deadlineId;
    private String supervisorId;
    private String groupId;
    private String title;
    private Date dueDate;

    public Deadline(int deadlineId, String supervisorId, String groupId, String title, Date dueDate) {
        this.deadlineId = deadlineId;
        this.supervisorId = supervisorId;
        this.groupId = groupId;
        this.title = title;
        this.dueDate = dueDate;
    }

    public int getDeadlineId() { return deadlineId; }
    public String getSupervisorId() { return supervisorId; }
    public String getGroupId() { return groupId; }
    public String getTitle() { return title; }
    public Date getDueDate() { return dueDate; }
}
