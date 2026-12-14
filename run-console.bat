@echo off
rem Impulse Sports Club - build and run the console demo (no JavaFX needed)
setlocal EnableDelayedExpansion
cd /d "%~dp0"
if exist out-console rmdir /s /q out-console
rem every .java file except the gui package; quoted paths so folders with spaces work
(for /r src %%f in (*.java) do (set "f=%%f" & if "!f:\gui\=!"=="!f!" echo "!f:\=/!")) > sources.txt
javac -d out-console @sources.txt
if errorlevel 1 (
    del sources.txt
    exit /b 1
)
del sources.txt
java -cp out-console sportsclub.Main
endlocal
