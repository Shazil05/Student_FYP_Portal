CREATE DATABASE IF NOT EXISTS orthanc_db;
USE orthanc_db;

-- Users Table (Single Table Inheritance Strategy)
CREATE TABLE IF NOT EXISTS Users (
    user_id VARCHAR(50) PRIMARY KEY, -- Using String ID as per prompt implication ("entering a User ID")
    password VARCHAR(255) NOT NULL, -- Added password column
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL, -- 'STUDENT', 'SUPERVISOR', 'COORDINATOR'
    group_id INT, -- For Students
    availability TEXT -- For Supervisors (simple text storage for slots)
);

-- Groups Table
CREATE TABLE IF NOT EXISTS Groups (
    group_id INT AUTO_INCREMENT PRIMARY KEY,
    supervisor_id VARCHAR(50),
    FOREIGN KEY (supervisor_id) REFERENCES Users(user_id)
);

-- Projects Table
CREATE TABLE IF NOT EXISTS Projects (
    project_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    group_id INT,
    supervisor_id VARCHAR(50),
    deadline DATE,
    FOREIGN KEY (group_id) REFERENCES Groups(group_id),
    FOREIGN KEY (supervisor_id) REFERENCES Users(user_id)
);

-- Documents Table
CREATE TABLE IF NOT EXISTS Documents (
    doc_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    path VARCHAR(255) NOT NULL,
    metadata TEXT,
    project_id INT,
    FOREIGN KEY (project_id) REFERENCES Projects(project_id)
);

-- Announcements Table
CREATE TABLE IF NOT EXISTS Announcements (
    ann_id INT AUTO_INCREMENT PRIMARY KEY,
    message TEXT NOT NULL,
    posted_by VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (posted_by) REFERENCES Users(user_id)
);

-- SupervisionRequests Table
CREATE TABLE IF NOT EXISTS SupervisionRequests (
    req_id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    supervisor_id VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING', -- 'PENDING', 'ACCEPTED', 'REJECTED'
    FOREIGN KEY (group_id) REFERENCES Groups(group_id),
    FOREIGN KEY (supervisor_id) REFERENCES Users(user_id)
);

-- Comments Table
CREATE TABLE IF NOT EXISTS Comments (
    comment_id INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    comment_text TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES Projects(project_id),
    FOREIGN KEY (user_id) REFERENCES Users(user_id)
);

-- Insert some dummy data for testing
-- Insert Comprehensive Test Data

-- 1. Users (Students, Supervisors, Coordinators)
INSERT INTO Users (user_id, password, name, email, role, availability) VALUES 
-- Students
('S001', 'S001', 'Alice Student', 'alice@test.com', 'STUDENT', NULL),
('S002', 'S002', 'Bob Student', 'bob@test.com', 'STUDENT', NULL),
('S003', 'S003', 'Charlie Student', 'charlie@test.com', 'STUDENT', NULL),
('S004', 'S004', 'Diana Student', 'diana@test.com', 'STUDENT', NULL),
('S005', 'S005', 'Eve Student', 'eve@test.com', 'STUDENT', NULL),
('S006', 'S006', 'Frank Student', 'frank@test.com', 'STUDENT', NULL),
-- Supervisors
('SUP01', 'SUP01', 'Dr. Smith', 'smith@test.com', 'SUPERVISOR', 'Mon 10-12, Wed 14-16'),
('SUP02', 'SUP02', 'Prof. Johnson', 'johnson@test.com', 'SUPERVISOR', 'Tue 09-11, Thu 13-15'),
('SUP03', 'SUP03', 'Dr. Williams', 'williams@test.com', 'SUPERVISOR', 'Fri 10-12'),
-- Coordinators
('COORD1', 'COORD1', 'Prof. Admin', 'admin@test.com', 'COORDINATOR', NULL),
('COORD2', 'COORD2', 'Dr. Organizer', 'organizer@test.com', 'COORDINATOR', NULL)
ON DUPLICATE KEY UPDATE name=name;

-- 2. Groups
INSERT INTO Groups (group_id, supervisor_id) VALUES 
(1, 'SUP01'), -- Alice & Bob (Supervised by Dr. Smith)
(2, 'SUP02'), -- Charlie & Diana (Supervised by Prof. Johnson)
(3, NULL);    -- Eve & Frank (No supervisor yet)

-- Update Students with Group IDs
UPDATE Users SET group_id = 1 WHERE user_id IN ('S001', 'S002');
UPDATE Users SET group_id = 2 WHERE user_id IN ('S003', 'S004');
UPDATE Users SET group_id = 3 WHERE user_id IN ('S005', 'S006');

-- 3. Projects
INSERT INTO Projects (project_id, title, group_id, supervisor_id) VALUES 
(101, 'AI-Based Traffic Management', 1, 'SUP01'),
(102, 'Blockchain Voting System', 2, 'SUP02'),
(103, 'Smart Home Automation (Past)', NULL, 'SUP01'), -- Past project
(104, 'E-Commerce Microservices (Past)', NULL, 'SUP03'); -- Past project

-- 4. Documents
INSERT INTO Documents (name, path, metadata, project_id) VALUES 
('Proposal.pdf', 'storage/proposal_101.pdf', 'Initial Proposal | Status: Approved', 101),
('DesignDoc.docx', 'storage/design_101.docx', 'Chapter 1-3 | Feedback: Good start', 101),
('Code_v1.zip', 'storage/code_102.zip', 'Alpha Release', 102),
('FinalReport.pdf', 'storage/final_103.pdf', 'Final Report 2023', 103);

-- 5. Announcements
INSERT INTO Announcements (message, posted_by) VALUES 
('Welcome to the FYP Portal! Please form groups by Friday.', 'COORD1'),
('Mid-term evaluations are scheduled for next week.', 'COORD1'),
('New template for final reports is available.', 'COORD2');

-- 6. Supervision Requests
INSERT INTO SupervisionRequests (group_id, supervisor_id, status) VALUES 
(3, 'SUP03', 'PENDING'),  -- Eve & Frank asking Dr. Williams
(1, 'SUP01', 'ACCEPTED'), -- History of acceptance
(2, 'SUP02', 'ACCEPTED'),
(3, 'SUP01', 'REJECTED'); -- They tried Dr. Smith first
