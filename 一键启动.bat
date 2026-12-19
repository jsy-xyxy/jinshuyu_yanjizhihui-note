@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
title 研记智汇 - 一键启动
cd /d "%~dp0"

echo.
echo   ============================================
echo    研记智汇 - 考研考点智能摘抄整理系统
echo   ============================================
echo.
echo   正在启动，请稍候... 首次约需十几秒。
echo.

set "AI_API_KEY="
set "MYSQL_EXE="

REM ---------- 1. 定位 mysql.exe ----------
where mysql >nul 2>&1
if %errorlevel%==0 (
  for /f "delims=" %%i in ('where mysql') do (
    set "MYSQL_EXE=%%i"
    goto :foundmysql
  )
)
if exist "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if exist "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"
if exist "C:\Program Files\MySQL\MySQL Server 5.7\bin\mysql.exe" set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 5.7\bin\mysql.exe"

:foundmysql
REM ---------- 2. 自动探测 MySQL root 密码（换机器也不用改脚本） ----------
set "MYSQL_PWD="
if defined MYSQL_EXE (
  for %%p in (123456 root password 123456789 admin mysql 1234) do (
    if not defined MYSQL_PWD (
      "%MYSQL_EXE%" -u root -p%%p -e "SELECT 1" >nul 2>&1
      if !errorlevel!==0 set "MYSQL_PWD=%%p"
    )
  )
)

REM ---------- 3. 幂等导入数据库 ----------
if defined MYSQL_EXE if defined MYSQL_PWD (
  "%MYSQL_EXE%" -u root -p%MYSQL_PWD% -e "USE yanji_zhihui" >nul 2>&1
  if !errorlevel!==0 (
    echo   首次运行，正在导入数据库...
    "%MYSQL_EXE%" -u root -p%MYSQL_PWD% --default-character-set=utf8mb4 < "sql\init.sql" >nul 2>&1
    if !errorlevel!==0 echo   [提示] 自动导入失败，将尝试用现有数据库继续启动。
  )
)

REM ---------- 4. 启动后端：优先用预编译包 app.jar，秒启动 ----------
set "DB_USER=root"
set "DB_PASSWORD=YOUR_DB_PASSWORD"
set "AI_API_KEY=%AI_API_KEY%"

if exist "app.jar" (
  echo   使用预编译包启动...
  start "研记智汇后端（关闭此窗口即停止服务）" cmd /k "java -jar app.jar"
) else (
  echo   未找到预编译包，改用源码启动（首次需编译约 1-2 分钟）...
  start "研记智汇后端（关闭此窗口即停止服务）" cmd /k "mvn spring-boot:run"
)

REM ---------- 5. 轮询 8080 端口，就绪后自动打开浏览器 ----------
set /a "tries=0"
:waitloop
powershell -NoProfile -Command "$c=New-Object Net.Sockets.TcpClient;try{$c.Connect('127.0.0.1',8080);$c.Close();exit 0}catch{exit 1}" >nul 2>&1
if %errorlevel%==0 goto :ready
set /a "tries+=1"
if %tries% GEQ 90 (
  echo.
  echo   [超时] 服务启动超时。请查看标题为"研记智汇后端"窗口的报错。
  echo   常见原因：8080 端口被占用、MySQL 未运行。
  pause
  exit /b 1
)
timeout /t 2 /nobreak >nul
goto :waitloop

:ready
start "" "http://localhost:8080/login.html"
echo.
echo   ============================================
echo    启动完成！
echo    地址：http://localhost:8080/login.html
echo    账号：admin      密码：123456
echo    停止服务：关闭"研记智汇后端"窗口即可
echo   ============================================
echo.
pause
