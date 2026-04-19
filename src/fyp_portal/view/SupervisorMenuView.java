package fyp_portal.view;

import fyp_portal.controller.SupervisorController;
import java.util.Scanner;

public class SupervisorMenuView {
    private final SupervisorController supervisorController;
    private final Scanner scanner;

    public SupervisorMenuView() {
        this.supervisorController = new SupervisorController();
        this.scanner = new Scanner(System.in);
    }

    public boolean showMenu(String userId) {
        System.out.println("\n--- Supervisor Menu ---");
        System.out.println("1. Post Availability");
        System.out.println("2. Accept/Reject Request");
        System.out.println("3. Track Performance");
        System.out.println("4. Review Document");
        System.out.println("5. Manage Deadlines");
        System.out.println("6. View Pending Requests");
        System.out.println("7. View Group Documents");
        System.out.println("8. Post Project Comment");
        System.out.println("9. View Project Discussion");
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
                showPostAvailabilityMenu(userId);
                break;
            case 2:
                System.out.print("Enter Request ID: ");
                int reqId = Integer.parseInt(scanner.nextLine());
                System.out.print("Decision (ACCEPTED/REJECTED): ");
                String decision = scanner.nextLine();
                supervisorController.acceptRejectSupervisionRequest(reqId, decision);
                break;
            case 3:
                System.out.print("Enter Group ID: ");
                int gid = Integer.parseInt(scanner.nextLine());
                supervisorController.trackPerformance(gid, userId);
                break;
            case 4:
                showReviewDocumentMenu();
                break;
            case 5:
                System.out.print("Enter Group ID: ");
                String grpId = scanner.nextLine();
                System.out.print("Enter Deadline Title: ");
                String dlTitle = scanner.nextLine();
                System.out.print("Enter Deadline Date (YYYY-MM-DD): ");
                String date = scanner.nextLine();
                supervisorController.setDeadline(userId, grpId, dlTitle, date);
                break;
            case 6:
                supervisorController.viewPendingRequests(userId);
                break;
            case 7:
                System.out.print("Enter Group ID: ");
                int groupId = Integer.parseInt(scanner.nextLine());
                supervisorController.viewGroupDocuments(userId, groupId);
                break;
            case 8:
                System.out.print("Enter Group ID: ");
                int g8 = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter comment: ");
                String c8 = scanner.nextLine();
                supervisorController.addProjectComment(userId, g8, c8);
                break;
            case 9:
                System.out.print("Enter Group ID: ");
                int g9 = Integer.parseInt(scanner.nextLine());
                supervisorController.viewProjectComments(g9, userId);
                break;
            case 0:
                return false;
            default:
                System.out.println("Invalid option.");
        }
        return true;
    }

    private void showPostAvailabilityMenu(String userId) {
        System.out.print("Enter max number of students/groups you can supervise: ");
        int slots = Integer.parseInt(scanner.nextLine());
        supervisorController.postAvailability(userId, slots);
    }

    private void showReviewDocumentMenu() {
        System.out.print("Enter Document ID: ");
        int docId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter Feedback: ");
        String feedback = scanner.nextLine();
        supervisorController.addFeedback(docId, feedback);
    }
}
