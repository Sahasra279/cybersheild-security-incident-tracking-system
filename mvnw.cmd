@echo off
setlocal
set "DIR=%~dp0"
set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12"
set "PATH=%JAVA_HOME%\bin;%DIR%tools\apache-maven-3.9.6\bin;%PATH%"

"%DIR%tools\apache-maven-3.9.6\bin\mvn.cmd" -s "%DIR%tools\settings.xml" %*
endlocal

