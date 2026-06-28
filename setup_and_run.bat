@echo off
echo Memory Tiles Game Setup and Launcher
echo ===================================
echo.

set JAVAFX_VERSION=17.0.9
set JAVAFX_URL=https://download2.gluonhq.com/openjfx/%JAVAFX_VERSION%/openjfx-%JAVAFX_VERSION%_windows-x64_bin-sdk.zip
set JAVAFX_ZIP=javafx-sdk.zip
set JAVAFX_DIR=javafx-sdk-%JAVAFX_VERSION%

echo Checking if JavaFX is already downloaded...
if not exist %JAVAFX_DIR% (
    echo JavaFX not found. Downloading JavaFX SDK %JAVAFX_VERSION%...
    echo This may take a few minutes depending on your internet connection.
    
    echo Downloading from: %JAVAFX_URL%
    echo To: %JAVAFX_ZIP%
    
    powershell -Command "& {Invoke-WebRequest -Uri '%JAVAFX_URL%' -OutFile '%JAVAFX_ZIP%'}"
    
    if %ERRORLEVEL% NEQ 0 (
        echo Failed to download JavaFX. Please download it manually from:
        echo https://gluonhq.com/products/javafx/
        pause
        exit /b
    )
    
    echo Extracting JavaFX...
    powershell -Command "& {Expand-Archive -Path '%JAVAFX_ZIP%' -DestinationPath '.'}"
    
    if %ERRORLEVEL% NEQ 0 (
        echo Failed to extract JavaFX. Please extract it manually.
        pause
        exit /b
    )
    
    echo Cleaning up...
    del %JAVAFX_ZIP%
)

echo.
echo JavaFX SDK is ready.
echo.

set JAVAFX_LIB=%CD%\%JAVAFX_DIR%\lib
echo JavaFX library path: %JAVAFX_LIB%

echo Compiling the game...
javac --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml MemoryGame.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Compilation failed! Please check the error messages above.
    pause
    exit /b
)

echo.
echo Running the game...
java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml MemoryGame

echo.
echo Game closed.
pause