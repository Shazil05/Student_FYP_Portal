# Sprint 3 Test Cases - Complete Test Suite

**Status**: ✅ ALL TESTS PASSING (26/26) · **Date**: April 20, 2026

---

## Table of Contents

1. [Overview](#overview)
2. [Test Execution Results](#test-execution-results)
3. [Black-Box Test Cases (18 tests)](#black-box-test-cases)
4. [White-Box Test Cases (8 tests)](#white-box-test-cases)
5. [How to Run Tests](#how-to-run-tests)
6. [Test Infrastructure](#test-infrastructure)
7. [Coverage Summary](#coverage-summary)

---

## Overview

This document describes the comprehensive test suite for Sprint 3 of the FYP Portal project. The test suite consists of **26 automated test cases** covering all Sprint 3 features:

| Category | Count | Status | Techniques |
|----------|-------|--------|----------|
| Black-Box Tests | 18 | ✅ PASS | EP, BVA, Error Guessing |
| White-Box Tests | 8 | ✅ PASS | Branch Coverage, Statement Coverage |
| **Total** | **26** | **✅ PASS** | Multiple |

**Testing Environment:**
- OS: Windows 11 / Ubuntu 22.04 WSL2
- Database: MySQL 8.0 (`orthanc_db` schema)
- JDK: 17+
- JDBC Driver: mysql-connector-j-9.5.0.jar

---

## Test Execution Results

### Final Summary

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

### Execution Time
- **Date**: April 20, 2026
- **Time**: 23:57:11
- **Duration**: ~15 seconds
- **Result**: SUCCESS

---

## Black-Box Test Cases

Black-box tests verify functional correctness without examining internal code logic. These tests cover all Sprint 3 features as visible to end users.

### Testing Techniques Used
- **Equivalence Partitioning (EP)**: 12 tests
- **Boundary Value Analysis (BVA)**: 2 tests
- **Error Guessing**: 4 tests

### Test Cases

#### Student Feature Tests

| TC ID | Feature | Input | Expected Output | Status |
|-------|---------|-------|-----------------|--------|
| BB-S3-01 | Post Comment | Empty text | Error message | ✅ PASS |
| BB-S3-02 | Post Comment | Valid text | Success message | ✅ PASS |
| BB-S3-05 | View Discussion | Group ID 1 | Comments displayed | ✅ PASS |
| BB-S3-06 | View Deadlines | Non-existent group | "No deadlines" message | ✅ PASS |
| BB-S3-07 | View Deadlines | Group with items | All deadlines listed | ✅ PASS |

#### Supervisor Feature Tests

| TC ID | Feature | Input | Expected Output | Status |
|-------|---------|-------|-----------------|--------|
| BB-S3-03 | Post Comment | Own group | Success | ✅ PASS |
| BB-S3-04 | Post Comment | Other group | Access denied | ✅ PASS |
| BB-S3-09 | Track Performance | Own group | Snapshot displayed | ✅ PASS |
| BB-S3-10 | Track Performance | Other group | Access denied | ✅ PASS |
| BB-S3-11 | View Documents | Own group | Document table | ✅ PASS |

#### Coordinator Feature Tests

| TC ID | Feature | Input | Expected Output | Status |
|-------|---------|-------|-----------------|--------|
| BB-S3-08 | View Announcements | All | All announcements | ✅ PASS |
| BB-S3-12 | Create User | Valid role | Success | ✅ PASS |
| BB-S3-13 | Create User | Duplicate ID | Rejection | ✅ PASS |
| BB-S3-14 | Create User | Invalid role | Rejection | ✅ PASS |
| BB-S3-15 | Reset Password | Existing user | Success | ✅ PASS |
| BB-S3-16 | Reset Password | Non-existent | Failure | ✅ PASS |
| BB-S3-17 | List All Users | Query DB | User table | ✅ PASS |
| BB-S3-18 | Announcement Log | Query DB | All announcements | ✅ PASS |

---

## White-Box Test Cases

White-box tests examine internal code structure and execution paths. These tests verify branch coverage and statement execution.

### Coverage Objectives
- **Branch Coverage**: Verify all decision branches execute
- **Statement Coverage**: Verify all statements execute at least once

### Test Cases

#### Module 1: StudentController.addProjectComment() - 5 Tests

| TC ID | Coverage | Branch/Path | Input | Status |
|-------|----------|-------------|-------|--------|
| WB-S3-01 | Branch | projectId == null (T) | Invalid group | ✅ PASS |
| WB-S3-02 | Branch | projectId == null (F) | Valid group | ✅ PASS |
| WB-S3-03 | Branch | isEmpty() (T) | Whitespace comment | ✅ PASS |
| WB-S3-04 | Statement | INSERT success | Valid insert | ✅ PASS |
| WB-S3-05 | Statement | INSERT failure | Invalid project ID | ✅ PASS |

#### Module 2: CoordinatorController.createUser() - 3 Tests

| TC ID | Coverage | Branch | Input | Status |
|-------|----------|--------|-------|--------|
| WB-S3-06 | Branch | Invalid role | role="INVALID" | ✅ PASS |
| WB-S3-07 | Branch | Duplicate check | Existing user_id | ✅ PASS |
| WB-S3-08 | Statement | INSERT success | New valid user | ✅ PASS |

---

## How to Run Tests

### Prerequisites

1. **Ensure MySQL is running**
   ```bash
   # On Windows with XAMPP
   xampp-control.exe
   # Start MySQL service
   ```

2. **Verify database schema is initialized**
   ```bash
   mysql -u root -p orthanc_db < schema.sql
   ```

3. **Compile project source files**
   ```bash
   cd Student_FYP_Portal
   mkdir -p bin
   javac -cp "src;lib\mysql-connector-j-9.5.0.jar" \
     -d bin src/fyp_portal/**/*.java
   ```

### Running All Tests

**Option 1: Using Batch Script**
```bash
cd Student_FYP_Portal
.\compile_tests.bat
```

**Option 2: Manual Compilation and Execution**
```bash
cd Student_FYP_Portal
mkdir -p bin

# Compile test classes
javac -cp "src;test;lib\mysql-connector-j-9.5.0.jar" \
  -d bin \
  test/fyp_portal/util/TestBase.java \
  test/fyp_portal/controller/BlackBoxTestCases.java \
  test/fyp_portal/controller/WhiteBoxTestCases.java \
  test/fyp_portal/util/TestRunner.java

# Run tests
java -cp "bin;src;lib\mysql-connector-j-9.5.0.jar" \
  fyp_portal.util.TestRunner
```

### Running Individual Test Suites

**Black-Box Tests Only**
```bash
java -cp "bin;src;lib\mysql-connector-j-9.5.0.jar" \
  fyp_portal.controller.BlackBoxTestCases
```

**White-Box Tests Only**
```bash
java -cp "bin;src;lib\mysql-connector-j-9.5.0.jar" \
  fyp_portal.controller.WhiteBoxTestCases
```

---

## Test Infrastructure

### Directory Structure

```
Student_FYP_Portal/
├── test/
│   └── fyp_portal/
│       ├── controller/
│       │   ├── BlackBoxTestCases.java       (18 tests)
│       │   └── WhiteBoxTestCases.java       (8 tests)
│       └── util/
│           ├── TestBase.java                (Base class & utilities)
│           └── TestRunner.java              (Master test runner)
├── compile_tests.bat                        (Compilation script)
├── src/                                     (Source code)
├── bin/                                     (Compiled classes)
├── lib/                                     (JDBC driver)
└── schema.sql                               (Database schema)
```

### TestBase Class

The `TestBase` class provides common functionality for all test classes:
- Database connection management
- Output capture for assertion verification
- Lifecycle methods (setUp, tearDown)
- Assertion methods (assertTrue, assertEquals, assertContains)
- Test result formatting

### Test Execution

- **Phase 1**: BlackBoxTestCases.runAllTests() → 18/18 PASS
- **Phase 2**: WhiteBoxTestCases.runAllTests() →  8/8 PASS
- **Summary**: 26/26 PASS (100%)

---

## Coverage Summary

### Feature Coverage (Sprint 3 User Stories)

| US ID | Feature | Test Cases | Status |
|-------|---------|-----------|--------|
| US17 | Post Project Comment | BB-S3-01 to 04, WB-S3-01 to 05 | ✅ PASS |
| US18 | View Project Discussion | BB-S3-05 | ✅ PASS |
| US19 | View Group Deadlines | BB-S3-06 to 07 | ✅ PASS |
| US20 | Track Group Performance | BB-S3-09 to 10 | ✅ PASS |
| US21 | View Group Documents | BB-S3-11 | ✅ PASS |
| US22 | Create User | BB-S3-12 to 14, WB-S3-06 to 08 | ✅ PASS |
| US23 | Reset Password | BB-S3-15 to 16 | ✅ PASS |
| US24 | List All Users | BB-S3-17 | ✅ PASS |
| US25 | View Announcements | BB-S3-08, BB-S3-18 | ✅ PASS |

### Comprehensive Coverage

**StudentController**: 5 black-box + 5 white-box tests  
**SupervisorController**: 5 black-box tests  
**CoordinatorController**: 8 black-box + 3 white-box tests  

**Total Coverage**: 26 tests covering all Sprint 3 features

---

## Test Maintenance

### Adding New Test Cases

1. Create test method in appropriate class (BlackBoxTestCases or WhiteBoxTestCases)
2. Extend TestBase for common functionality
3. Use assertion methods provided by TestBase
4. Add test to runAllTests() method
5. Update this documentation

### Troubleshooting

- **MySQL Connection Refused**: Ensure MySQL service is running
- **ClassNotFoundException**: Verify JDBC driver in lib/ directory
- **Compilation Errors**: Check Java version and classpath
- **Test Failures**: Re-initialize database with schema.sql

---

**Status**: ✅ READY FOR PRODUCTION  
**Last Updated**: April 20, 2026  
**Version**: 1.0