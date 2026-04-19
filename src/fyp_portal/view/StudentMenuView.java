package fyp_portal.view;

import fyp_portal.controller.StudentController;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class StudentMenuView {
    private final StudentController studentController;
    private final Scanner scanner;

    public StudentMenuView() {
        this.studentController = new StudentController();
        this.scanner = new Scanner(System.in);
    }

    public boolean showMenu(String userId) {
        System.out.println("\n--- Student Menu ---");
        System.out.println("1. Form Group");
        System.out.println("2. Search Past FYPs");
        System.out.println("3. View Project Details");
        System.out.println("4. Upload Document");
        System.out.println("5. Send Supervision Request");
        System.out.println("6. View Deadlines");
        System.out.println("7. View Announcements");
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
                System.out.print("Enter other student IDs (comma separated): ");
                String ids = scanner.nextLine();
                List<String> studentIds = new ArrayList<>(Arrays.asList(ids.split(",")));
                studentController.formGroup(userId, studentIds);
                break;
            case 2:
                System.out.print("Enter search query: ");
                String query = scanner.nextLine();
                studentController.searchProjects(query);
                break;
            case 3:
                Integer groupId3 = studentController.getGroupIdForStudent(userId);
                if (groupId3 == null) {
                    System.out.println("No group assigned yet.");
                    break;
                }
                studentController.viewProjectDetails(groupId3);
                
                System.out.print("View Document Feedback? (Y/N): ");
                String viewFeed = scanner.nextLine();
                if (viewFeed.equalsIgnoreCase("Y")) {
                    studentController.viewDocumentFeedback(groupId3);
                }
                break;
            case 4:
                Integer groupId4 = studentController.getGroupIdForStudent(userId);
                if (groupId4 == null) {
                    System.out.println("No group assigned yet.");
                    break;
                }
                System.out.print("Enter Document Title: ");
                String title = scanner.nextLine();
                System.out.print("Enter file path: ");
                String path = scanner.nextLine();
                studentController.uploadDocument(groupId4, title, path);
                break;
            case 5:
                Integer gid = studentController.getGroupIdForStudent(userId);
                if (gid == null) {
                    System.out.println("No group assigned yet.");
                    break;
                }
                System.out.print("Enter Supervisor ID: ");
                String supId = scanner.nextLine();
                studentController.sendSupervisionRequest(gid, supId);
                break;
            case 6:
                Integer groupId6 = studentController.getGroupIdForStudent(userId);
                if (groupId6 == null) {
                    System.out.println("No group assigned yet.");
                    break;
                }
                studentController.viewMyDeadlines(groupId6);
                break;
            case 7:
                studentController.viewAnnouncements();
                break;
            case 8:
                Integer groupId8 = studentController.getGroupIdForStudent(userId);
                if (groupId8 == null) {
                    System.out.println("No group assigned yet.");
                    break;
                }
                System.out.print("Enter comment: ");
                String comment = scanner.nextLine();
                studentController.addProjectComment(userId, groupId8, comment);
                break;
            case 9:
                Integer groupId9 = studentController.getGroupIdForStudent(userId);
                if (groupId9 == null) {
                    System.out.println("No group assigned yet.");
                    break;
                }
                studentController.viewProjectComments(groupId9);
                break;
            case 0:
                return false;
            default:
                System.out.println("Invalid option.");
        }
        return true;
    }
}
