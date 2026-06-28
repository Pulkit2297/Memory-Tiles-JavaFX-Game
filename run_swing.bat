@echo off
echo Running Memory Game (Swing version)...

REM Set the path to the current directory
set CURRENT_DIR=%~dp0
echo Current directory: %CURRENT_DIR%

REM Compile the Swing version
echo Compiling the game...
javac "%CURRENT_DIR%MemoryGameSwing.java"

REM Run the Swing version
echo.
echo Running the game...
java -cp "%CURRENT_DIR%" MemoryGameSwing

pause