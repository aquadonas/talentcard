@echo off
set SCRIPT_DIR=%~dp0
set GRADLE_HOME=%USERPROFILE%\.gradle\wrapper\dists
java -jar "%SCRIPT_DIR%gradle\wrapper\gradle-wrapper.jar" %*
