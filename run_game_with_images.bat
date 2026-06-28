@echo off
echo Memory Tiles Game with Images Launcher
echo ====================================
echo.

REM Check if JavaFX path is provided
if "%1"=="" (
    echo Please provide the path to your JavaFX SDK lib folder
    echo Example: run_game_with_images.bat "C:\path\to\javafx-sdk\lib"
    exit /b
)

echo Compiling the game...
javac --module-path %1 --add-modules javafx.controls,javafx.fxml MemoryGameWithImages.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Compilation failed! Please make sure JavaFX is installed correctly.
    exit /b
)

echo.
echo Running the game...
java --module-path %1 --add-modules javafx.controls,javafx.fxml MemoryGameWithImages

echo.
echo Game closed.