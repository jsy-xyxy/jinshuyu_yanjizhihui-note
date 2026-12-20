@echo off
setlocal EnableDelayedExpansion
title 研记智汇 - 一键打包提交

echo ============================================================
echo   研记智汇 - 一键打包提交脚本
echo ============================================================
echo.
echo  本脚本会自动排除编译缓存和本地密钥，保留 app.jar（秒启动），
echo  生成符合官方命名规范的 zip 压缩包到本项目根目录。
echo.

cd /d "%~dp0"

set /p XUEHAO=请输入学号（直接回车则跳过）: 
set /p STUNAME=请输入姓名（直接回车则跳过）: 

if "%XUEHAO%"=="" set XUEHAO=学号
if "%STUNAME%"=="" set STUNAME=姓名

set ZIPNAME=%XUEHAO%_%STUNAME%_研记智汇_轨道B.zip

echo.
echo  正在打包，请稍候...
echo  目标文件: %ZIPNAME%

rem 若已存在同名压缩包先删除，避免旧内容混入
if exist "%ZIPNAME%" del /f /q "%ZIPNAME%"

rem 使用 Windows 系统自带 bsdtar 打 zip；排除缓存、git、密钥、日志、临时缩略图
%CWINDIR%\System32\tar.exe -a -cf "%ZIPNAME%" ^
  --exclude=".git" ^
  --exclude="target" ^
  --exclude=".idea" ^
  --exclude="node_modules" ^
  --exclude="dist" ^
  --exclude="*.log" ^
  --exclude="*.miora" ^
  --exclude="application-local.yml" ^
  --exclude="*.class" ^
  --exclude="%ZIPNAME%" ^
  -C "%~dp0" .

if %ERRORLEVEL% NEQ 0 (
  echo.
  echo [失败] 打包出错，请检查上方提示。
  pause
  exit /b 1
)

echo.
echo ============================================================
echo  [完成] 压缩包已生成: %~dp0%ZIPNAME%
echo.
echo  压缩包已排除: .git / target / .idea / node_modules / dist
echo               本地密钥 application-local.yml / 日志 / 缩略图
echo  已保留: app.jar（解压后双击即可秒启动）
echo.
echo  提交前请确认压缩包内 README.md 首页已填写 Git 仓库链接。
echo ============================================================
echo.
pause
