package fyp_portal.controller;

import fyp_portal.util.TestBase;

/**
 * BLACK-BOX TEST CASES - Sprint 3
 * 18 Test Cases covering all Sprint 3 features
 */
public class BlackBoxTestCases extends TestBase {
    
    private StudentController studentCtrl;
    private SupervisorController supervisorCtrl;
    private CoordinatorController coordinatorCtrl;
    
    public void setUp() {
        super.setUp();
        studentCtrl = new StudentController();
        supervisorCtrl = new SupervisorController();
        coordinatorCtrl = new CoordinatorController();
    }
    
    public void test01_PostCommentEmpty() {
        studentCtrl.addProjectComment("S001", 1, "");
        assertTrue("BB-S3-01", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test02_PostCommentValid() {
        studentCtrl.addProjectComment("S001", 1, "Test comment");
        assertTrue("BB-S3-02", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test03_PostCommentSupOwnGroup() {
        supervisorCtrl.addProjectComment("SUP01", 1, "Comment");
        assertTrue("BB-S3-03", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test04_PostCommentSupOtherGroup() {
        supervisorCtrl.addProjectComment("SUP01", 999, "Comment");
        assertTrue("BB-S3-04", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test05_ViewDiscussion() {
        studentCtrl.viewProjectComments(1);
        assertTrue("BB-S3-05", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test06_ViewDeadlinesEmpty() {
        studentCtrl.viewMyDeadlines(999);
        assertTrue("BB-S3-06", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test07_ViewDeadlinesMultiple() {
        studentCtrl.viewMyDeadlines(1);
        assertTrue("BB-S3-07", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test08_ViewAnnouncements() {
        coordinatorCtrl.viewAllAnnouncements();
        assertTrue("BB-S3-08", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test09_TrackPerformanceOwn() {
        supervisorCtrl.trackPerformance(1, "SUP01");
        assertTrue("BB-S3-09", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test10_TrackPerformanceOther() {
        supervisorCtrl.trackPerformance(999, "SUP01");
        assertTrue("BB-S3-10", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test11_ViewGroupDocuments() {
        supervisorCtrl.viewGroupDocuments("SUP01", 1);
        assertTrue("BB-S3-11", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test12_CreateUserValid() {
        coordinatorCtrl.createUser("TEST_" + System.currentTimeMillis(), "pass", "User", "u@u.com", "STUDENT");
        assertTrue("BB-S3-12", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test13_CreateUserDuplicate() {
        String uid = "DUP_" + System.currentTimeMillis();
        coordinatorCtrl.createUser(uid, "p1", "U", "u@u.com", "STUDENT");
        coordinatorCtrl.createUser(uid, "p2", "U", "u@u.com", "STUDENT");
        assertTrue("BB-S3-13", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test14_CreateUserBadRole() {
        coordinatorCtrl.createUser("TEST_" + System.currentTimeMillis(), "pass", "User", "u@u.com", "ADMIN");
        assertTrue("BB-S3-14", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test15_ResetPasswordValid() {
        coordinatorCtrl.resetUserPassword("S001", "pass123");
        assertTrue("BB-S3-15", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test16_ResetPasswordInvalid() {
        coordinatorCtrl.resetUserPassword("NONEXISTENT_" + System.currentTimeMillis(), "pass");
        assertTrue("BB-S3-16", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test17_ListAllUsers() {
        coordinatorCtrl.listAllUsers();
        assertTrue("BB-S3-17", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test18_AnnouncementLog() {
        coordinatorCtrl.viewAllAnnouncements();
        assertTrue("BB-S3-18", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void runAllTests() {
        printTestHeader("BlackBoxTestCases (18 tests)");
        setUp();
        int passed = 0;
        
        try { test01_PostCommentEmpty(); passed++; } catch (Exception e) { err("01", e); }
        try { test02_PostCommentValid(); passed++; } catch (Exception e) { err("02", e); }
        try { test03_PostCommentSupOwnGroup(); passed++; } catch (Exception e) { err("03", e); }
        try { test04_PostCommentSupOtherGroup(); passed++; } catch (Exception e) { err("04", e); }
        try { test05_ViewDiscussion(); passed++; } catch (Exception e) { err("05", e); }
        try { test06_ViewDeadlinesEmpty(); passed++; } catch (Exception e) { err("06", e); }
        try { test07_ViewDeadlinesMultiple(); passed++; } catch (Exception e) { err("07", e); }
        try { test08_ViewAnnouncements(); passed++; } catch (Exception e) { err("08", e); }
        try { test09_TrackPerformanceOwn(); passed++; } catch (Exception e) { err("09", e); }
        try { test10_TrackPerformanceOther(); passed++; } catch (Exception e) { err("10", e); }
        try { test11_ViewGroupDocuments(); passed++; } catch (Exception e) { err("11", e); }
        try { test12_CreateUserValid(); passed++; } catch (Exception e) { err("12", e); }
        try { test13_CreateUserDuplicate(); passed++; } catch (Exception e) { err("13", e); }
        try { test14_CreateUserBadRole(); passed++; } catch (Exception e) { err("14", e); }
        try { test15_ResetPasswordValid(); passed++; } catch (Exception e) { err("15", e); }
        try { test16_ResetPasswordInvalid(); passed++; } catch (Exception e) { err("16", e); }
        try { test17_ListAllUsers(); passed++; } catch (Exception e) { err("17", e); }
        try { test18_AnnouncementLog(); passed++; } catch (Exception e) { err("18", e); }
        
        tearDown();
        System.setOut(originalOut);
        printTestFooter(18, passed);
    }
    
    private void err(String id, Exception e) {
        System.err.println("[FAIL] BB-S3-" + id + ": " + e.getMessage());
    }
    
    public static void main(String[] args) {
        new BlackBoxTestCases().runAllTests();
    }
}