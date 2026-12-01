@echo off
REM ============================================================
REM  Sports Club Management System - build script (Windows)
REM  Requires: JDK 21 on PATH
REM ============================================================
setlocal

set "ROOT=%~dp0"
set "LIB=%ROOT%lib"
set "SRC=%ROOT%src\main\java"
set "RES=%ROOT%src\main\resources"
set "OUT=%ROOT%out"

if not exist "%OUT%" mkdir "%OUT%"

echo [1/3] Collecting sources...
dir /s /b "%SRC%\*.java" > "%OUT%\sources.txt"

echo [2/3] Compiling with JavaFX module path...
javac --release 21 -encoding UTF-8 ^
      --module-path "%LIB%" ^
      --add-modules javafx.controls,javafx.fxml ^
      -d "%OUT%\classes" ^
      @"%OUT%\sources.txt"
if errorlevel 1 goto :fail

echo [3/3] Copying resources...
if exist "%RES%" xcopy /E /I /Y /Q "%RES%\*" "%OUT%\classes\" >nul

echo.
echo BUILD OK  ->  %OUT%\classes
goto :eof

:fail
echo.
echo BUILD FAILED
exit /b 1
