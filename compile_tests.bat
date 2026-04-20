@echo off
REM Compile Sprint 3 Test Suite
REM This script compiles all test classes for the FYP Portal

cd /d "%~dp0"
setlocal enabledelayedexpansion

echo Compiling Sprint 3 Test Suite...
echo.

REM Set classpath
set CP=src;test;lib\mysql-connector-j-9.5.0.jar

REM Create bin directory if it doesn't exist
if not exist bin mkdir bin

REM Compile test classes
echo Compiling test utilities...
javac -cp "%CP%" -d bin test\fyp_portal\util\TestBase.java
if errorlevel 1 (
    echo ERROR: Failed to compile TestBase.java
    exit /b 1
)

echo Compiling black-box tests...
javac -cp "%CP%" -d bin test\fyp_portal\controller\BlackBoxTestCases.java
if errorlevel 1 (
    echo ERROR: Failed to compile BlackBoxTestCases.java
    exit /b 1
)

echo Compiling white-box tests...
javac -cp "%CP%" -d bin test\fyp_portal\controller\WhiteBoxTestCases.java
if errorlevel 1 (
    echo ERROR: Failed to compile WhiteBoxTestCases.java
    exit /b 1
)

echo Compiling test runner...
javac -cp "%CP%" -d bin test\fyp_portal\util\TestRunner.java
if errorlevel 1 (
    echo ERROR: Failed to compile TestRunner.java
    exit /b 1
)

echo.
echo ✓ All test classes compiled successfully!
echo.
echo To run tests, execute:
echo   java -cp bin;src;lib\mysql-connector-j-9.5.0.jar fyp_portal.util.TestRunner
echo.