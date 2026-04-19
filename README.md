# Orthanc FYP Portal

Java + MySQL FYP management system with both:
- CLI mode (`fyp_portal.Main`)
- Desktop UI mode (`fyp_portal.ui.PortalUI`)

## 1) After Cloning: Setup Steps

### Prerequisites
- Java JDK 17+
- MySQL running locally on `localhost:3306`
- MySQL user: `root`
- MySQL password: empty string (`""`)

If your MySQL root has a password, update these constants in `src/fyp_portal/database/Database.java`:
- `URL`
- `USER`
- `PASSWORD`

Current DB target is:
- `jdbc:mysql://localhost:3306/orthanc_db`

### Initialize Database
From project root (`Student_FYP_Portal`):

```powershell
$cp = "lib/mysql-connector-j-9.5.0.jar"
$src = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -cp $cp -d bin $src
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.database.DatabaseInit
```

This creates DB/tables and inserts seed test data.

### Compile Project
```powershell
$cp = "lib/mysql-connector-j-9.5.0.jar"
$src = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -cp $cp -d bin $src
```

## 2) How to Run

### Run CLI App
```powershell
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.Main
```

### Run Desktop UI
```powershell
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.ui.PortalUI
```

### Run Full Sprint 3 Terminal Demo (Auto)
```powershell
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.DemoTerminalRunner
```

## 3) Demo/Test Credentials (Seeded)

### Coordinator
- User ID: `COORD1`
- Password: `COORD1`

### Supervisor
- User ID: `SUP01`
- Password: `SUP01`

### Student
- User ID: `S001`
- Password: `S001`

## 4) Recommended Demo Flow (for Presentation)

### A) Coordinator Demo
1. Login as `COORD1`
2. Action: list all users
3. Action: create user
   - User ID: `S778`
   - Password: `S778`
   - Name: `Demo Student`
   - Email: `s778@test.com`
   - Role: `STUDENT`
4. Action: reset password
   - User ID: `S778`
   - New Password: `S778NEW`
5. Action: broadcast announcement
   - Message: `Sprint 3 review on monday 11am`
6. Action: view announcement log

Expected: user list table, successful create/reset messages, announcement appears in log.

### B) Supervisor Demo
1. Login as `SUP01`
2. Action: post availability
   - Max slots: `5`
3. Action: set deadline
   - Group ID: `1`
   - Title: `submit sprint 3 report`
   - Due Date: `2026-04-20`
4. Action: track performance
   - Group ID: `1`
5. Action: view group documents
   - Group ID: `1`
6. Action: post project comment
   - Group ID: `1`
   - Comment: `good progress. polish ui labels before final demo`
7. Action: view project discussion
   - Group ID: `1`

Expected: performance snapshot, docs list, comment visible in discussion.

### C) Student Demo
1. Login as `S001`
2. Action: view announcements
3. Action: view deadlines
4. Action: post project comment
   - Comment: `ui flow tested. looks smooth now`
5. Action: view project discussion
6. Action: view project details
7. Action: view document feedback

Expected: deadlines sorted by date, announcements shown newest-first, comment appears in discussion.

## 5) Notes / Troubleshooting

- If login fails for all users:
  1. Ensure MySQL server is running.
  2. Re-run DB init:
     ```powershell
     java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.database.DatabaseInit
     ```

- If `User ID already exists` appears during demo user creation, pick another ID (e.g., `S779`).

- If compiling in PowerShell, use `;` in classpath. In Linux/WSL use `:` instead.

## 6) Prompt for an AI Agent (Full Auto: Clone -> Build -> UI Launch)

Copy-paste this prompt into your AI coding agent system:

```text
You are an autonomous setup agent. Execute the full setup and run for Orthanc FYP Portal on Windows PowerShell.

Goal:
1) Clone the repo
2) Compile the project
3) Initialize database with seed data
4) Run a quick terminal demo validation
5) Launch the desktop UI app

Repository:
https://github.com/Shazil05/Student_FYP_Portal

Workspace target:
C:\Users\hkals\Desktop\UNI-sem5\os-ass2\fyp-work

Requirements:
- Java JDK 17+ must be available
- MySQL must be running at localhost:3306
- MySQL root user expected as root with empty password unless configured otherwise

Steps to execute:
1. Create/open workspace folder and clone:
   - mkdir -Force "C:\Users\hkals\Desktop\UNI-sem5\os-ass2\fyp-work"
   - cd "C:\Users\hkals\Desktop\UNI-sem5\os-ass2\fyp-work"
   - git clone https://github.com/Shazil05/Student_FYP_Portal
   - cd Student_FYP_Portal

2. Compile all Java source files:
   - $cp = "lib/mysql-connector-j-9.5.0.jar"
   - $src = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
   - New-Item -ItemType Directory -Path bin -Force | Out-Null
   - javac -cp $cp -d bin $src

3. Initialize DB/schema/seed data:
   - java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.database.DatabaseInit

4. Run terminal demo and save output:
   - java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.DemoTerminalRunner | Tee-Object -FilePath "../Sprint3_Terminal_Demo_Output.txt"

5. Launch desktop UI:
   - java -cp "bin;lib/mysql-connector-j-9.5.0.jar" fyp_portal.ui.PortalUI

Success criteria:
- Compile exits with code 0
- Database init finishes without fatal errors
- Demo runner prints coordinator/supervisor/student sections
- UI window opens

If any step fails:
- Print exact failing command and error
- Attempt one automatic fix
- Re-run failed step
- If still failing, stop and report actionable next step
```
