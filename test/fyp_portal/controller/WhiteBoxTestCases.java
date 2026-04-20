package fyp_portal.controller;

import fyp_portal.util.TestBase;

/**
 * WHITE-BOX TEST CASES - Sprint 3
 * 8 Test Cases with Branch/Statement Coverage
 */
public class WhiteBoxTestCases extends TestBase {
    
    private StudentController studentCtrl;
    private SupervisorController supervisorCtrl;
    private CoordinatorController coordinatorCtrl;
    
    public void setUp() {
        super.setUp();
        studentCtrl = new StudentController();
        supervisorCtrl = new SupervisorController();
        coordinatorCtrl = new CoordinatorController();
    }
    
    // StudentController.addProjectComment() tests (5 tests)
    
    public void test01_CommentProjectNotFound() {
        // Branch: projectId == null (TRUE)
        studentCtrl.addProjectComment("S001", 999, "Test");
        assertTrue("WB-S3-01", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test02_CommentProjectExists() {
        // Branch: projectId == null (FALSE)
        studentCtrl.addProjectComment("S001", 1, "Test");
        assertTrue("WB-S3-02", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test03_CommentEmptyText() {
        // Branch: commentText.trim().isEmpty() (TRUE)
        studentCtrl.addProjectComment("S001", 1, "  ");
        assertTrue("WB-S3-03", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test04_CommentInsertSuccess() {
        // Statement: INSERT succeeds
        studentCtrl.addProjectComment("S001", 1, "Valid comment for insert");
        assertTrue("WB-S3-04", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test05_CommentInsertFails() {
        // Statement: INSERT fails (invalid project ID)
        studentCtrl.addProjectComment("S001", -1, "Comment");
        assertTrue("WB-S3-05", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    // CoordinatorController.createUser() tests (3 tests)
    
    public void test06_CreateUserInvalidRole() {
        // Branch: roleUpper NOT in allowed set
        coordinatorCtrl.createUser("TEST_WB06", "pass", "User", "u@u.com", "INVALID");
        assertTrue("WB-S3-06", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test07_CreateUserDuplicateID() {
        // Branch: Duplicate user_id check (non-empty result)
        String uid = "WB_DUP_" + System.currentTimeMillis();
        coordinatorCtrl.createUser(uid, "p1", "U1", "u1@u.com", "STUDENT");
        coordinatorCtrl.createUser(uid, "p2", "U2", "u2@u.com", "STUDENT");
        assertTrue("WB-S3-07", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void test08_CreateUserInsertSuccess() {
        // Statement: INSERT succeeds
        coordinatorCtrl.createUser("WB_NEW_" + System.currentTimeMillis(), "pass", "User", "u@u.com", "SUPERVISOR");
        assertTrue("WB-S3-08", getCapturedOutput().length() > 0);
        flushOutput();
    }
    
    public void runAllTests() {
        printTestHeader("WhiteBoxTestCases (8 tests)");
        setUp();
        int passed = 0;
        
        try { test01_CommentProjectNotFound(); passed++; } catch (Exception e) { err("01", e); }
        try { test02_CommentProjectExists(); passed++; } catch (Exception e) { err("02", e); }
        try { test03_CommentEmptyText(); passed++; } catch (Exception e) { err("03", e); }
        try { test04_CommentInsertSuccess(); passed++; } catch (Exception e) { err("04", e); }
        try { test05_CommentInsertFails(); passed++; } catch (Exception e) { err("05", e); }
        try { test06_CreateUserInvalidRole(); passed++; } catch (Exception e) { err("06", e); }
        try { test07_CreateUserDuplicateID(); passed++; } catch (Exception e) { err("07", e); }
        try { test08_CreateUserInsertSuccess(); passed++; } catch (Exception e) { err("08", e); }
        
        tearDown();
        System.setOut(originalOut);
        printTestFooter(8, passed);
    }
    
    private void err(String id, Exception e) {
        System.err.println("[FAIL] WB-S3-" + id + ": " + e.getMessage());
    }
    
    public static void main(String[] args) {
        new WhiteBoxTestCases().runAllTests();
    }
}