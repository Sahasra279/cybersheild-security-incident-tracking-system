@echo off
echo ===================================================
echo   CYBERSHIELD: Executing Automated System Test Suite
echo ===================================================
set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12"
set "PATH=%JAVA_HOME%\bin;%PATH%"

call "%~dp0mvnw.cmd" test
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ===================================================
    echo [SUCCESS] All CyberShield system tests passed!
    echo ===================================================
) else (
    echo.
    echo [ERROR] Test suite execution failed.
)
pause

