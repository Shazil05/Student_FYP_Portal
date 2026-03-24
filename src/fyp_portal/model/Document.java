package fyp_portal.model;

import java.sql.Timestamp;

public class Document {
    private int docId;
    private String groupId;
    private String title;
    private String filePath;
    private Timestamp uploadDate;
    private String supervisorFeedback;

    public Document(int docId, String groupId, String title, String filePath, Timestamp uploadDate, String supervisorFeedback) {
        this.docId = docId;
        this.groupId = groupId;
        this.title = title;
        this.filePath = filePath;
        this.uploadDate = uploadDate;
        this.supervisorFeedback = supervisorFeedback;
    }

    public int getDocId() { return docId; }
    public String getGroupId() { return groupId; }
    public String getTitle() { return title; }
    public String getFilePath() { return filePath; }
    public Timestamp getUploadDate() { return uploadDate; }
    public String getSupervisorFeedback() { return supervisorFeedback; }

    public void setSupervisorFeedback(String supervisorFeedback) {
        this.supervisorFeedback = supervisorFeedback;
    }
}
