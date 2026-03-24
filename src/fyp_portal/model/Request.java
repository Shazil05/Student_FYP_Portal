package fyp_portal.model;

/**
 * Represents a Supervision Request.
 */
public class Request {
    private int requestId;
    private int groupId;
    private String supervisorId;
    private String status;

    public Request(int requestId, int groupId, String supervisorId, String status) {
        this.requestId = requestId;
        this.groupId = groupId;
        this.supervisorId = supervisorId;
        this.status = status;
    }

    public int getRequestId() {
        return requestId;
    }

    public int getGroupId() {
        return groupId;
    }

    public String getSupervisorId() {
        return supervisorId;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return String.format("Request #%d | Group: %d | Supervisor: %s | Status: %s",
                requestId, groupId, supervisorId, status);
    }
}
