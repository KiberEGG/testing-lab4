@echo off
cd /d "%~dp0"
if exist "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if exist "..\maven\bin\mvn.cmd" (
 call "..\maven\bin\mvn.cmd" "-Dmaven.repo.local=%~dp0..\m2" test
) else (
 call mvn test
)
pause
