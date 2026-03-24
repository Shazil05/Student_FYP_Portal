package fyp_portal.model;

public class SupervisorAvailability {
    private String supervisorId;
    private int maxSlots;
    private int currentSlots;

    public SupervisorAvailability(String supervisorId, int maxSlots, int currentSlots) {
        this.supervisorId = supervisorId;
        this.maxSlots = maxSlots;
        this.currentSlots = currentSlots;
    }

    public String getSupervisorId() { return supervisorId; }
    public int getMaxSlots() { return maxSlots; }
    public int getCurrentSlots() { return currentSlots; }
}
