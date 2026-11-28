@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\check_project.ps1"
if errorlevel 1 (echo CHECK FAILED. See errors above.) else (echo CHECK PASSED.)
pause
