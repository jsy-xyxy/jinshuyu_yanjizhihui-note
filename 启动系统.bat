@echo off
setlocal
cd /d "%~dp0"
set "JAVA_EXE=D:\java\jdk-17.0.16\bin\javaw.exe"
set "URL=http://localhost:8080/login.html"
rem 浏览器由本脚本在服务就绪后统一打开，避免程序内再开一个标签页
set "APP_OPEN_BROWSER=false"

rem 数据库账号与 AI 密钥放在同目录的 application-local.yml（已被 .gitignore 忽略，不会提交）
if not exist "%~dp0application-local.yml" (
  echo [INFO] application-local.yml not found. Copy application-local.yml.example to application-local.yml and fill in your MySQL / AI settings.
)

rem Already running? Just open the browser.
netstat -ano | findstr /C:":8080 " | findstr /C:"LISTENING" >nul 2>nul
if not errorlevel 1 (
  start "" "%URL%"
  exit /b 0
)

if not exist "%JAVA_EXE%" (
  echo [ERROR] Java 17 not found at %JAVA_EXE%
  pause
  exit /b 1
)
if not exist "%~dp0app.jar" (
  echo [ERROR] app.jar not found in %~dp0
  pause
  exit /b 1
)

start "" "%JAVA_EXE%" -jar "%~dp0app.jar"

rem Wait for the service, then open the login page.
powershell -NoProfile -Command "for($i=0;$i -lt 50;$i++){ try { $r=Invoke-WebRequest -Uri '%URL%' -UseBasicParsing -TimeoutSec 2; if($r.StatusCode -eq 200){ Start-Process '%URL%'; exit 0 } } catch {}; Start-Sleep -Milliseconds 500 }; Write-Host 'Service did not respond within 25 seconds.'"
exit /b 0
