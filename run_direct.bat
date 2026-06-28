@echo off
echo Running Memory Game directly...

REM Set the path to the current directory
set CURRENT_DIR=%~dp0
echo Current directory: %CURRENT_DIR%

REM Try to run the simple test program
echo Compiling and running test program...
javac "%CURRENT_DIR%TestJava.java"
java -cp "%CURRENT_DIR%" TestJava

REM Try to run the memory game
echo.
echo Attempting to run Memory Game...
java -cp "%CURRENT_DIR%" MemoryGame

pause