package fyp_portal;

import fyp_portal.database.Database;
import fyp_portal.model.*;
import fyp_portal.view.*;
import fyp_portal.util.DatabaseInitializer;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Database db = new Database();

    public static void main(String[] args) {
        // Run database initialization for Sprint 2 features
        DatabaseInitializer.initialize();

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
        StudentMenuView studentMenuView = new StudentMenuView();
        SupervisorMenuView supervisorMenuView = new SupervisorMenuView();
        CoordinatorMenuView coordinatorMenuView = new CoordinatorMenuView();

        while (running) {
            try {
                switch (role.toUpperCase()) {
                    case "STUDENT":
                        running = studentMenuView.showMenu(userId);
                        break;
                    case "SUPERVISOR":
                        running = supervisorMenuView.showMenu(userId);
                        break;
                    case "COORDINATOR":
                        running = coordinatorMenuView.showMenu(userId);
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
}
