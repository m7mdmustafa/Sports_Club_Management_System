@echo off
REM ============================================================
REM  Sports Club Management System - console self test (Windows)
REM  Run build.bat first.
REM ============================================================
setlocal
set "ROOT=%~dp0"
set "LIB=%ROOT%lib"
set "OUT=%ROOT%out\test-classes"
set "MAIN=%ROOT%out\classes"

if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"

dir /s /b "%ROOT%src\test\java\*.java" > "%ROOT%out\test-sources.txt"

javac --release 21 -encoding UTF-8 -cp "%MAIN%" -d "%OUT%" @"%ROOT%out\test-sources.txt"
if errorlevel 1 exit /b 1

java -cp "%MAIN%;%OUT%" com.cse.sportsclub.ClubSelfTest
