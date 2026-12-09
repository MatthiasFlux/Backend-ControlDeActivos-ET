@echo off
setlocal
cd /d "%~dp0"
java arranque\src\main\java\cl\torre\arranque\BackendCompleto.java %*
exit /b %errorlevel%

