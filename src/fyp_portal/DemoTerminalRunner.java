package fyp_portal;

import fyp_portal.controller.CoordinatorController;
import fyp_portal.controller.StudentController;
import fyp_portal.controller.SupervisorController;
import fyp_portal.util.DatabaseInitializer;

public class DemoTerminalRunner {
    public static void main(String[] args) {
        DatabaseInitializer.initialize();

        CoordinatorController coordinator = new CoordinatorController();
        SupervisorController supervisor = new SupervisorController();
        StudentController student = new StudentController();

        System.out.println("\n==============================");
        System.out.println("sprint 3 demo: coordinator");
        System.out.println("==============================");
        coordinator.listAllUsers();
        coordinator.createUser("S777", "S777", "Screenshot Student", "s777@test.com", "STUDENT");
        coordinator.resetUserPassword("S777", "S777NEW");
        coordinator.broadcastAnnouncement("COORD1", "sprint 3 review on monday 11am");
        coordinator.viewAllAnnouncements();

        System.out.println("\n==============================");
        System.out.println("sprint 3 demo: supervisor");
        System.out.println("==============================");
        supervisor.postAvailability("SUP01", 5);
        supervisor.setDeadline("SUP01", "1", "submit sprint 3 report", "2026-04-20");
        supervisor.trackPerformance(1, "SUP01");
        supervisor.viewGroupDocuments("SUP01", 1);
        supervisor.addProjectComment("SUP01", 1, "good progress. polish ui labels before final demo");
        supervisor.viewProjectComments(1, "SUP01");

        System.out.println("\n==============================");
        System.out.println("sprint 3 demo: student");
        System.out.println("==============================");
        Integer gid = student.getGroupIdForStudent("S001");
        if (gid == null) {
            System.out.println("student S001 has no group assigned");
            return;
        }

        student.viewAnnouncements();
        student.viewMyDeadlines(gid);
        student.addProjectComment("S001", gid, "ui flow tested. looks smooth now");
        student.viewProjectComments(gid);
        student.viewProjectDetails(gid);
        student.viewDocumentFeedback(gid);

        System.out.println("\n==============================");
        System.out.println("demo finished");
        System.out.println("==============================");
    }
}
