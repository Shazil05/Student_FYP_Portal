package fyp_portal.model;

/**
 * Represents a Coordinator in the Student FYP Portal system.
 */
public class Coordinator extends User {

    public Coordinator(String userId, String name, String email) {
        super(userId, name, email, "COORDINATOR");
    }

    @Override
    public void displayDashboard() {
        System.out.println("\nWelcome to Coordinator Dashboard, " + name + "!");
        System.out.println("System Management Status: Active");
    }
}
