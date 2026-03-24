package fyp_portal.model;

import java.sql.Timestamp;

public class Announcement {
    private int announcementId;
    private String coordinatorId;
    private String message;
    private Timestamp createdAt;

    public Announcement(int announcementId, String coordinatorId, String message, Timestamp createdAt) {
        this.announcementId = announcementId;
        this.coordinatorId = coordinatorId;
        this.message = message;
        this.createdAt = createdAt;
    }

    public int getAnnouncementId() { return announcementId; }
    public String getCoordinatorId() { return coordinatorId; }
    public String getMessage() { return message; }
    public Timestamp getCreatedAt() { return createdAt; }
}
