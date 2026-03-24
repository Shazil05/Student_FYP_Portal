package fyp_portal;

import fyp_portal.database.Database;
import fyp_portal.controller.*;
import fyp_portal.model.*;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Database db = new Database();
    private static final ProjectController projectController = new ProjectController();
    private static final SupervisorController supervisorController = new SupervisorController();
    private static final CoordinatorController coordinatorController = new CoordinatorController();

    public static void main(String[] args) {
        System.out.println("Welcome to Student FYP Portal");
        System.out.print("Enter User ID to Login: ");
        String userId = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        List<Map<String, Object>> users = db.executeQuery("SELECT * FROM Users WHERE user_id = ?", userId);
        if (users.isEmpty()) {
            System.out.println("User not found.");
            return;
        }

        Map<String, Object> userData = users.get(0);
        String storedPassword = (String) userData.get("password");

        if (!password.equals(storedPassword)) {
            System.out.println("Invalid ID or Password"); // Adjusted to match US1 Sub-US requirement
            return;
        }

        String role = (String) userData.get("role");
        String name = (String) userData.get("name");
        String email = (String) userData.get("email");

        User currentUser;
        switch (role.toUpperCase()) {
            case "STUDENT":
                Integer gid = (Integer) userData.get("group_id");
                currentUser = new Student(userId, name, email, gid);
                break;
            case "SUPERVISOR":
                String avail = (String) userData.get("availability");
                currentUser = new Supervisor(userId, name, email, avail);
                break;
            case "COORDINATOR":
                currentUser = new Coordinator(userId, name, email);
                break;
            default:
                System.out.println("Unknown role.");
                return;
        }

        System.out.println("\nLogin Success! Welcome, " + currentUser.getName() + " [" + role + "]");
        currentUser.displayDashboard();

        boolean running = true;
        while (running) {
            try {
                switch (role.toUpperCase()) {
                    case "STUDENT":
                        running = showStudentMenu(userId);
                        break;
                    case "SUPERVISOR":
                        running = showSupervisorMenu(userId);
                        break;
                    case "COORDINATOR":
                        running = showCoordinatorMenu(userId);
                        break;
                    default:
                        System.out.println("Unknown role.");
                        running = false;
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private static boolean showStudentMenu(String userId) {
        System.out.println("\n--- Student Menu ---");
        System.out.println("1. Form Group");
        System.out.println("2. Search Past FYPs");
        System.out.println("3. View Project Details");
        System.out.println("4. Upload Document");
        System.out.println("5. Send Supervision Request");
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
                studentIds.add(userId); // Add self
                projectController.formProjectGroup(studentIds);
                break;
            case 2:
                System.out.print("Enter search query: ");
                String query = scanner.nextLine();
                projectController.searchPastFYPs(query);
                break;
            case 3:
                System.out.print("Enter Project ID: ");
                int pid = Integer.parseInt(scanner.nextLine());
                Map<String, Object> proj = projectController.getProjectDetails(pid);
                if (proj != null) {
                    System.out.println("Title: " + proj.get("title"));
                    System.out.println("Supervisor: " + proj.get("supervisor_id"));
                    System.out.println("Deadline: " + proj.get("deadline"));
                } else {
                    System.out.println("Project not found.");
                }
                break;
            case 4:
                System.out.print("Enter Project ID: ");
                int projId = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter file path: ");
                String path = scanner.nextLine();
                projectController.uploadDocument(projId, new File(path));
                break;
            case 5:
                System.out.print("Enter Group ID: ");
                int gid = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter Supervisor ID: ");
                String supId = scanner.nextLine();
                projectController.sendSupervisionRequest(gid, supId);
                break;
            case 0:
                return false;
            default:
                System.out.println("Invalid option.");
        }
        return true;
    }

    private static boolean showSupervisorMenu(String userId) {
        System.out.println("\n--- Supervisor Menu ---");
        System.out.println("1. Post Availability");
        System.out.println("2. Accept/Reject Request");
        System.out.println("3. Track Performance");
        System.out.println("4. Review Document");
        System.out.println("5. Manage Deadlines");
        System.out.println("6. View Pending Requests");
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
                System.out.print("Enter availability slots: ");
                String slots = scanner.nextLine();
                supervisorController.postAvailability(userId, slots);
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
                supervisorController.trackPerformance(gid);
                break;
            case 4:
                System.out.print("Enter Document ID: ");
                int docId = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter Feedback: ");
                String feedback = scanner.nextLine();
                supervisorController.reviewDocuments(docId, feedback);
                break;
            case 5:
                System.out.print("Enter Project ID: ");
                int pid = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter Deadline Date: ");
                String date = scanner.nextLine();
                supervisorController.manageDeadlines(pid, date);
                break;
            case 6:
                supervisorController.viewPendingRequests(userId);
                break;
            case 0:
                return false;
            default:
                System.out.println("Invalid option.");
        }
        return true;
    }

    private static boolean showCoordinatorMenu(String userId) {
        System.out.println("\n--- Coordinator Menu ---");
        System.out.println("1. Monitor Overall Activity");
        System.out.println("2. Post Announcement");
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
                coordinatorController.monitorOverallActivity();
                break;
            case 2:
                System.out.print("Enter announcement message: ");
                String msg = scanner.nextLine();
                coordinatorController.postAnnouncement(msg, userId);
                break;
            case 0:
                return false;
            default:
                System.out.println("Invalid option.");
        }
        return true;
    }
}
