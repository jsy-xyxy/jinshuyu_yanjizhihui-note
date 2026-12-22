@echo off
setlocal
set "FOUND="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr /C:":8080 " ^| findstr /C:"LISTENING"') do (
  taskkill /F /PID %%a >nul 2>nul
  set "FOUND=1"
)
if defined FOUND (
  echo Service on port 8080 stopped.
) else (
  echo No service is listening on port 8080.
)
timeout /t 2 >nul
exit /b 0
