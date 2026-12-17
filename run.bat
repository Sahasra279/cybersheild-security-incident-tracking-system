@echo off
echo ===================================================
echo   LAUNCHING CYBERSHIELD SOC INCIDENT TRACKER
echo ===================================================
set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12"
set "PATH=%JAVA_HOME%\bin;%PATH%"

java -cp "%~dp0target\classes;%~dp0lib\*" com.cybershield.Main
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [NOTE] If classes are missing, run build.bat first.
    pause
)

