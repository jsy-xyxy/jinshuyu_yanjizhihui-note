@echo off
setlocal
cd /d "%~dp0"
title 研记智汇 - 启动系统
set "JAVA_EXE=D:\java\jdk-17.0.16\bin\javaw.exe"
if not exist "%JAVA_EXE%" if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javaw.exe" set "JAVA_EXE=%JAVA_HOME%\bin\javaw.exe"
if not exist "%JAVA_EXE%" set "JAVA_EXE=javaw.exe"
set "URL=http://localhost:8080/login.html"
rem 浏览器由本脚本在服务就绪后统一打开，避免程序内再开一个标签页
set "APP_OPEN_BROWSER=false"

rem 数据库账号与 AI 密钥放在同目录的 application-local.yml（已被 .gitignore 忽略，不会提交）
if not exist "%~dp0application-local.yml" (
  echo [错误] 缺少 application-local.yml，无法连接数据库。
  echo 请把同目录的 application-local.yml.example 复制一份并改名为 application-local.yml，
  echo 然后用记事本打开，填好本机 MySQL 账号密码和 AI 密钥后再双击本脚本。
  pause
  exit /b 1
)

rem 服务已在运行则直接打开登录页
netstat -ano | findstr /C:":8080 " | findstr /C:"LISTENING" >nul 2>nul
if not errorlevel 1 (
  start "" "%URL%"
  exit /b 0
)

if not exist "%JAVA_EXE%" (
  echo [错误] 未找到 Java 17：%JAVA_EXE%
  echo 请安装 JDK 17，或用记事本修改本脚本里的 JAVA_EXE 路径。
  pause
  exit /b 1
)
if not exist "%~dp0app.jar" (
  echo [错误] 未找到 app.jar，请确认它与本脚本在同一目录。
  pause
  exit /b 1
)

start "" "%JAVA_EXE%" -jar "%~dp0app.jar"

powershell -NoProfile -Command "for($i=0;$i -lt 50;$i++){ try { $r=Invoke-WebRequest -Uri '%URL%' -UseBasicParsing -TimeoutSec 2; if($r.StatusCode -eq 200){ Start-Process '%URL%'; exit 0 } } catch {}; Start-Sleep -Milliseconds 500 }; exit 1"
if errorlevel 1 (
  echo [提示] 服务启动较慢或尚未就绪，请稍等几秒后手动打开：%URL%
  pause
)
exit /b 0
