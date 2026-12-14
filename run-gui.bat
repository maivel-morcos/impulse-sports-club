@echo off
rem ================================================================
rem  Impulse Sports Club - build and start the member app (JavaFX)
rem  Usage:  run-gui.bat                (uses JAVAFX_HOME, or the default below)
rem          run-gui.bat C:\path\to\javafx-sdk
rem ================================================================
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if not "%~1"=="" set "JAVAFX_HOME=%~1"
if "%JAVAFX_HOME%"=="" set "JAVAFX_HOME=%USERPROFILE%\Downloads\openjfx-27.0.1.1_windows-x64_bin-sdk\javafx-sdk-27.0.1.1"

if not exist "%JAVAFX_HOME%\lib\javafx.controls.jar" (
    echo JavaFX SDK not found at "%JAVAFX_HOME%".
    echo Download it from https://gluonhq.com/products/javafx/ and run:  run-gui.bat C:\path\to\javafx-sdk
    exit /b 1
)

if exist out rmdir /s /q out
rem quoted paths with forward slashes, so folders with spaces work
(for /r src %%f in (*.java) do (set "f=%%f" & echo "!f:\=/!")) > sources.txt
javac --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    echo Compilation failed.
    exit /b 1
)
del sources.txt
rem resources: the Mulish font files and the Impulse logo
xcopy /e /i /q /y src\sportsclub\gui\fonts out\sportsclub\gui\fonts >nul
xcopy /e /i /q /y src\sportsclub\gui\images out\sportsclub\gui\images >nul

java --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics -cp out sportsclub.gui.Launcher
endlocal
