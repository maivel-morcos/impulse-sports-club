@echo off
rem ================================================================
rem  Impulse Sports Club - build and run the JUnit 5 unit tests
rem  Needs lib\junit-platform-console-standalone-1.11.4.jar (included)
rem  No JavaFX needed: the tests only use the model classes.
rem ================================================================
setlocal EnableDelayedExpansion
cd /d "%~dp0"
set "JUNIT=lib\junit-platform-console-standalone-1.11.4.jar"

if exist out-test rmdir /s /q out-test
rem every .java file in src (except the gui package) and in test
(for /r src %%f in (*.java) do (set "f=%%f" & if "!f:\gui\=!"=="!f!" echo "!f:\=/!")) > sources.txt
(for /r test %%f in (*.java) do (set "f=%%f" & echo "!f:\=/!")) >> sources.txt
javac -cp "%JUNIT%" -d out-test @sources.txt
if errorlevel 1 (
    del sources.txt
    echo Compilation failed.
    exit /b 1
)
del sources.txt

java -jar "%JUNIT%" execute --class-path out-test --scan-class-path
endlocal
