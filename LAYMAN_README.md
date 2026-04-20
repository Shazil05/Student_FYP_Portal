# Student FYP Portal — Plain English Guide

> If you can read this and explain it to a friend, you understand the project. That's the goal.

---

## What Is This?

This is a **Final Year Project (FYP) management system** built with Java and MySQL. Think of it like a mini web portal (but running on your terminal or desktop) that helps three types of people manage FYP-related tasks at a university:

| Who | What they do here |
|-----|-------------------|
| **Student** | Join groups, find supervisors, submit documents, post comments, check deadlines |
| **Supervisor** | Manage student groups, review documents, set deadlines, track progress |
| **Coordinator** | Oversee everything — create accounts, reset passwords, make announcements |

It's basically a simplified version of what universities already use (like ERP portals), but built from scratch in Java.

---

## How Does It Work? (Big Picture)

```
You open the app
        ↓
Login with your User ID + Password
        ↓
The system checks your role (Student / Supervisor / Coordinator)
        ↓
You see a menu with actions you're allowed to do
        ↓
You pick an action → the system talks to the database → shows you results
```

All the data (users, groups, announcements, comments, documents, etc.) lives in a **MySQL database** called `orthanc_db`. Every action you take reads from or writes to that database.

---

## Project Structure (What Each Folder Is)

```
Student_FYP_Portal/
│
├── src/                        ← All the main Java code lives here
│   └── fyp_portal/
│       ├── Main.java           ← Entry point: Login screen + role routing
│       ├── controller/         ← The "brains" — what each role can do
│       │   ├── StudentController.java
│       │   ├── SupervisorController.java
│       │   ├── CoordinatorController.java
│       │   └── ProjectController.java
│       ├── model/              ← Data blueprints (what a User, Group, Project etc. looks like)
│       ├── view/               ← The text menus users see and click through
│       ├── database/           ← Code that connects to and queries MySQL
│       └── ui/                 ← Desktop window version (optional swing GUI)
│
├── test/                       ← All test cases live here
│   └── fyp_portal/
│       ├── controller/
│       │   ├── BlackBoxTestCases.java   ← 18 functional tests
│       │   └── WhiteBoxTestCases.java   ← 8 code coverage tests
│       └── util/
│           ├── TestBase.java            ← Shared test utilities
│           └── TestRunner.java          ← Runs all 26 tests at once
│
├── lib/                        ← MySQL JDBC driver (lets Java talk to MySQL)
├── bin/                        ← Compiled .class files go here
├── schema.sql                  ← Creates all the database tables
├── compile_tests.bat           ← One-click script to compile + run tests (Windows)
└── TEST_CASES_README.md        ← Detailed test documentation
```

---

## The Three Roles Explained Simply

### Student
A student logs in and can:
- **Form a group** with other students
- **Send a request** to a supervisor to supervise their group
- **Post comments** in their project's discussion thread
- **See comments** from their whole group's discussion
- **Check deadlines** their supervisor has set
- **View announcements** from the coordinator
- **Upload/view documents** for their project

### Supervisor
A supervisor logs in and can:
- **Set availability** — how many groups they can supervise
- **Accept or reject** student group requests
- **Set deadlines** for groups they supervise
- **Post comments** on a group's project discussion
- **Track performance** — see how many documents a group uploaded, reviewed, etc.
- **View group documents** — see files attached to a group's project

### Coordinator
The coordinator is like the admin. They can:
- **Create user accounts** (students, supervisors, other coordinators)
- **Reset passwords** for any user
- **List all users** in the system
- **View all groups** and which supervisor manages each
- **Broadcast announcements** to everyone
- **View the announcement log** — all past announcements

---

## Database Tables (What Data Is Stored)

You don't need to memorize these, but here's a plain-English version of the database:

| Table | What it stores |
|-------|----------------|
| `Users` | Everyone's account: ID, password, name, email, role, group |
| `Groups` | Which students are grouped together and who supervises them |
| `Projects` | Each group's FYP title, deadline, supervisor |
| `SupervisionRequests` | Student groups asking supervisors to supervise them |
| `Documents` | Files uploaded by students for their project |
| `DocumentReviews` | Feedback supervisors give on submitted documents |
| `Announcements` | Messages broadcast by the coordinator to everyone |
| `Deadlines` | Due dates set by supervisors for specific groups |
| `ProjectComments` | Discussion thread messages for each project |
| `supervisor_availability` | How many groups each supervisor can handle |

---

## How to Run It

### Step 1 — Make sure you have these installed:
- Java JDK 17 or newer
- MySQL running on your machine (default port 3306)
- MySQL root user with an empty password (or update the password in `src/fyp_portal/database/Database.java`)

### Step 2 — Initialize the database (do this once):
```powershell
# In PowerShell, from the Student_FYP_Portal folder:
$cp = "lib/mysql-connector-j-9.5.0.jar"
$src = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -cp $cp -d bin $src
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.database.DatabaseInit
```
This creates all the tables and fills them with sample test data.

### Step 3 — Run the app:

**Terminal version (text menu):**
```powershell
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.Main
```

**Desktop window version:**
```powershell
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.ui.PortalUI
```

### Test Login Accounts (pre-loaded for you):

| Role | User ID | Password |
|------|---------|----------|
| Coordinator | `COORD1` | `COORD1` |
| Supervisor | `SUP01` | `SUP01` |
| Student | `S001` | `S001` |

---

## The Test Suite — What It Is and Why It Exists

After building a system, you need to **verify it actually works**. That's what tests are for. This project has **26 automated tests** organized into two categories:

### Black-Box Tests (18 tests)
> "I don't care how the code works inside — I just check if the output is correct."

These tests call a feature and check that *something sensible* comes back. They don't look at the code logic, just the result.

**Example:** Call "view deadlines for group 999" → expect the output to say "no deadlines" or similar. If nothing comes back at all, the test fails.

### White-Box Tests (8 tests)
> "I know exactly what code runs — I'm checking specific branches inside the code."

These tests target specific `if/else` decisions inside the code to make sure every path gets executed.

**Example:** Call `addProjectComment()` with a null group → this should trigger the `if (projectId == null)` branch → expect the output to say "No project found."

---

## All 26 Test Cases

### Black-Box Tests

| Test ID | What It Tests | Input | What We Expect |
|---------|--------------|-------|----------------|
| BB-S3-01 | Post comment — empty text | Submit `""` as comment | Error message shown |
| BB-S3-02 | Post comment — valid text | Submit `"Test comment"` | Success message shown |
| BB-S3-03 | Supervisor comments on own group | SUP01 posts on group 1 | Output produced (success) |
| BB-S3-04 | Supervisor comments on a group they don't own | SUP01 posts on group 999 | Access denied message |
| BB-S3-05 | View project discussion thread | View comments for group 1 | Comments shown |
| BB-S3-06 | View deadlines for a group with none | Group ID 999 (doesn't exist) | "No deadlines" message |
| BB-S3-07 | View deadlines for a real group | Group ID 1 (has deadlines) | List of deadlines shown |
| BB-S3-08 | View all announcements (coordinator) | Call viewAllAnnouncements | Announcement list shown |
| BB-S3-09 | Track performance — own group | SUP01 tracks group 1 | Performance snapshot shown |
| BB-S3-10 | Track performance — group they don't own | SUP01 tracks group 999 | Access denied message |
| BB-S3-11 | View group documents | SUP01 views docs for group 1 | Document table shown |
| BB-S3-12 | Create user — valid role | New student with valid data | "User created" message |
| BB-S3-13 | Create user — duplicate ID | Same user ID twice | "User ID already exists" error |
| BB-S3-14 | Create user — invalid role | Role = `"ADMIN"` (not allowed) | Invalid role error |
| BB-S3-15 | Reset password — existing user | Reset for `S001` | Success message |
| BB-S3-16 | Reset password — user doesn't exist | Reset for a random ID | Failure message |
| BB-S3-17 | List all users | Call listAllUsers | Table of all users |
| BB-S3-18 | View announcement log | Call viewAllAnnouncements | All announcements listed |

### White-Box Tests

These test **specific paths inside the code** — they're basically "what happens when this exact condition is true or false?"

| Test ID | What Code Path It Covers | Input | What We Expect |
|---------|--------------------------|-------|----------------|
| WB-S3-01 | `projectId == null` is **TRUE** | Student in group 999 (no project) | "No project found" message |
| WB-S3-02 | `projectId == null` is **FALSE** | Student in group 1 (valid project) | Continues normally, output produced |
| WB-S3-03 | `commentText.trim().isEmpty()` is **TRUE** | Comment = whitespace `"   "` | "Comment cannot be empty" |
| WB-S3-04 | INSERT comment succeeds | Valid student, valid group, real text | "Comment posted" message |
| WB-S3-05 | INSERT comment fails | Project ID = -1 (invalid) | Error handled gracefully |
| WB-S3-06 | Role validation — invalid role | `createUser(... "INVALID")` | "Invalid role" error message |
| WB-S3-07 | Duplicate user ID detected | Create same user ID twice | "User ID already exists" |
| WB-S3-08 | INSERT user succeeds | New unique user, valid role | "User created successfully" |

---

## How to Run the Tests

**Windows (easiest):**
```powershell
# From the Student_FYP_Portal folder:
.\compile_tests.bat
```

**Manual (any OS):**
```bash
# Compile
javac -cp "src;test;lib/mysql-connector-j-9.5.0.jar" -d bin \
  test/fyp_portal/util/TestBase.java \
  test/fyp_portal/controller/BlackBoxTestCases.java \
  test/fyp_portal/controller/WhiteBoxTestCases.java \
  test/fyp_portal/util/TestRunner.java

# Run
java -cp "bin;src;lib/mysql-connector-j-9.5.0.jar" fyp_portal.util.TestRunner
```

**What you should see when all tests pass:**
```
================================================================================
FINAL TEST EXECUTION SUMMARY
================================================================================

  Black-Box Tests:  18/18 PASSED  (100.0%)
  White-Box Tests:   8/8 PASSED  (100.0%)

  TOTAL:            26/26 PASSED  (100.0%)

  ✓ ALL TESTS PASSED - READY FOR DEPLOYMENT
================================================================================
```

---

## What Makes a Good Test? (Quick Explanation)

**Equivalence Partitioning (EP)** — Instead of testing every possible input (impossible), you group inputs into categories and test one from each. Example: for a role field, test one valid role (`STUDENT`) and one invalid role (`ADMIN`) — you don't need to test 100 invalid strings.

**Boundary Value Analysis (BVA)** — Test the edges. If a field has a minimum or maximum, test exactly at those limits. Empty string is the "boundary" of a text field.

**Error Guessing** — Think like a user who doesn't follow instructions. What if they type nothing? What if they use an ID that doesn't exist? Test those.

**Branch Coverage** — Make sure every `if` and `else` in the code runs at least once during testing.

**Statement Coverage** — Make sure every single line of code runs at least once.

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Login fails for all users | MySQL isn't running, or DB was never initialized. Run `DatabaseInit` again. |
| "User ID already exists" during demo | Pick a different ID (e.g., `S779` instead of `S778`) |
| Compilation fails | Make sure your `JAVA_HOME` is set and you're using Java 17+ |
| Tests throw connection error | MySQL not running. Start it via XAMPP or your MySQL service. |
| On Linux/Mac, classpath separator is `:` not `;` | Replace `;` with `:` in all `java -cp` commands |

---

## Repository

GitHub: [https://github.com/Shazil05/Student_FYP_Portal](https://github.com/Shazil05/Student_FYP_Portal)

**Test Results: 26/26 PASSED ✅**
