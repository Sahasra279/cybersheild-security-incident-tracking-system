@echo off
echo ===================================================
echo   CYBERSHIELD: Compiling Project with Apache Maven
echo ===================================================
call "%~dp0mvnw.cmd" clean package
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ===================================================
    echo [SUCCESS] Build and Compilation Completed!
    echo Compiled .class files are in: target\classes
    echo Packaged executable JAR is in: target\cybershield-1.0.0.jar
    echo ===================================================
) else (
    echo.
    echo [ERROR] Maven build failed.
)
pause
