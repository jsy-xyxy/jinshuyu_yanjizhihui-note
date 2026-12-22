@echo off
setlocal
cd /d "%~dp0"
set "FOUND="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr /C:":8080 " ^| findstr /C:"LISTENING"') do (
  taskkill /F /PID %%a >nul 2>nul
  set "FOUND=1"
)
if defined FOUND (
  echo 服务已停止（8080 端口已释放）。
) else (
  echo 8080 端口上没有正在运行的服务。
)
timeout /t 2 >nul
exit /b 0
