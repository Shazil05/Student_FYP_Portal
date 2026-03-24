package fyp_portal.model;

/**
 * Represents a Supervisor in the Student FYP Portal system.
 */
public class Supervisor extends User {
    private String availability;

    public Supervisor(String userId, String name, String email, String availability) {
        super(userId, name, email, "SUPERVISOR");
        this.availability = availability;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    @Override
    public void displayDashboard() {
        System.out.println("\nWelcome to Supervisor Dashboard, " + name + "!");
        System.out.println("Current Availability: " + (availability != null ? availability : "Not set"));
    }
}
