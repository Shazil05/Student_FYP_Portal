package fyp_portal.view;

import fyp_portal.controller.CoordinatorController;
import java.util.Scanner;

public class CoordinatorMenuView {
    private final CoordinatorController coordinatorController;
    private final Scanner scanner;

    public CoordinatorMenuView() {
        this.coordinatorController = new CoordinatorController();
        this.scanner = new Scanner(System.in);
    }

    public boolean showMenu(String userId) {
        System.out.println("\n--- Coordinator Menu ---");
        System.out.println("1. View All Groups & Projects");
        System.out.println("2. View All Supervisors & Availability");
        System.out.println("3. Broadcast Announcement");
        System.out.println("4. View Announcement Log");
        System.out.println("5. List All Users");
        System.out.println("6. Create User");
        System.out.println("7. Reset User Password");
        System.out.println("0. Exit");
        System.out.print("Select: ");

        String input = scanner.nextLine();
        int choice;
        try {
            choice = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return true;
        }

        switch (choice) {
            case 1:
                coordinatorController.viewAllGroups();
                break;
            case 2:
                coordinatorController.viewSupervisorAvailability();
                break;
            case 3:
                System.out.print("Enter announcement message text: ");
                String msg = scanner.nextLine();
                coordinatorController.broadcastAnnouncement(userId, msg);
                break;
            case 4:
                coordinatorController.viewAllAnnouncements();
                break;
            case 5:
                coordinatorController.listAllUsers();
                break;
            case 6:
                System.out.print("Enter new user id: ");
                String newId = scanner.nextLine();
                System.out.print("Enter password: ");
                String pass = scanner.nextLine();
                System.out.print("Enter full name: ");
                String name = scanner.nextLine();
                System.out.print("Enter email: ");
                String email = scanner.nextLine();
                System.out.print("Enter role (STUDENT/SUPERVISOR/COORDINATOR): ");
                String role = scanner.nextLine();
                coordinatorController.createUser(newId, pass, name, email, role);
                break;
            case 7:
                System.out.print("Enter user id: ");
                String uid = scanner.nextLine();
                System.out.print("Enter new password: ");
                String np = scanner.nextLine();
                coordinatorController.resetUserPassword(uid, np);
                break;
            case 0:
                return false;
            default:
                System.out.println("Invalid option.");
        }
        return true;
    }
}
