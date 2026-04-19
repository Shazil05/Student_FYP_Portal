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
