@echo off
REM ============================================================
REM  Sports Club Management System - run script (Windows)
REM  Run build.bat first.
REM ============================================================
setlocal

set "ROOT=%~dp0"
set "LIB=%ROOT%lib"
set "OUT=%ROOT%out\classes"

if not exist "%OUT%\com\cse\sportsclub\Main.class" (
    echo Classes not found. Running build.bat first...
    call "%ROOT%build.bat" || exit /b 1
)

java --module-path "%LIB%" ^
     --add-modules javafx.controls,javafx.fxml ^
     -cp "%OUT%" ^
     com.cse.sportsclub.Main
