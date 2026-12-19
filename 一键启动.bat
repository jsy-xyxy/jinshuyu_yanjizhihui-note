@echo off
chcp 65001 >nul
title 研记智汇 - 一键启动
cd /d "%~dp0"

echo.
echo   ============================================
echo    研记智汇 - 考研考点智能摘抄整理系统
echo   ============================================
echo.

REM ================= 配置区：一般只需改这一行 =================
REM 你的 MySQL root 密码。本机是 123456，换机器时改成那台机器的密码。
set "MYSQL_PWD=123456"
set "DB_USER=root"
REM AI 密钥：留空时登录/CRUD/筛选/绑定全部可用，只有 3 个 AI 按钮会提示未配置。
REM 如需使用 AI 按钮，把下面引号里填上你的密钥即可（如 DeepSeek 的 sk-xxx）。
set "AI_API_KEY="
REM ==========================================================

set "DB_PASSWORD=YOUR_DB_PASSWORD"
set "MYSQL_EXE="

echo [1/3] 检查数据库...

REM 1. 定位 mysql.exe：先查 PATH，再查常见安装路径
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
if not defined MYSQL_EXE (
  echo       [提示] 未找到 mysql.exe，跳过自动导库。
  echo              请手动用图形化工具执行 sql\init.sql 后重新运行本脚本。
  goto :startapp
)

REM 2. 幂等导入：数据库已存在则跳过，避免每次启动都重置数据
"%MYSQL_EXE%" -u %DB_USER% -p%MYSQL_PWD% -e "USE yanji_zhihui" >nul 2>&1
if %errorlevel%==0 (
  echo       数据库已存在，跳过导入。
  goto :startapp
)

echo       首次运行，正在导入数据库...
"%MYSQL_EXE%" -u %DB_USER% -p%MYSQL_PWD% --default-character-set=utf8mb4 < "sql\init.sql" >nul 2>&1
if %errorlevel%==0 (
  echo       数据库导入成功。
) else (
  echo       [错误] 数据库导入失败。请检查脚本顶部的 MYSQL_PWD 是否与本机 MySQL 密码一致。
  pause
  exit /b 1
)

:startapp
REM 3. 通过环境变量传配置，无需手动修改任何配置文件
set "DB_USER=%DB_USER%"
set "DB_PASSWORD=YOUR_DB_PASSWORD"
set "AI_API_KEY=%AI_API_KEY%"

echo [2/3] 正在启动后端服务（首次启动需编译，约 1-2 分钟）...
start "研记智汇后端（关闭此窗口即停止服务）" cmd /k "if exist target\yanji-zhihui-kaoyan-note-1.0.0.jar (java -jar target\yanji-zhihui-kaoyan-note-1.0.0.jar) else (mvn spring-boot:run)"

REM 4. 轮询 8080 端口，就绪后自动打开浏览器
echo [3/3] 等待服务就绪并打开浏览器...
set /a "tries=0"
:waitloop
powershell -NoProfile -Command "$c=New-Object Net.Sockets.TcpClient;try{$c.Connect('127.0.0.1',8080);$c.Close();exit 0}catch{exit 1}" >nul 2>&1
if %errorlevel%==0 goto :ready
set /a "tries+=1"
if %tries% GEQ 90 (
  echo.
  echo [超时] 服务启动超时。请查看标题为"研记智汇后端"的窗口中的报错信息。
  echo        常见原因：8080 端口被占用、Maven 依赖下载失败、数据库密码错误。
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
echo    访问地址：http://localhost:8080/login.html
echo    演示账号：admin      密码：123456
echo    停止服务：关闭"研记智汇后端"窗口即可
echo   ============================================
echo.
pause
