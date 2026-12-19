@echo off
chcp 65001 >nul
title 创建桌面图标

set "SHORTCUT=%USERPROFILE%\Desktop\研记智汇.lnk"
set "TARGET=%~dp0一键启动.bat"

powershell -NoProfile -Command "$s=New-Object -ComObject WScript.Shell; $sc=$s.CreateShortcut('%SHORTCUT%'); $sc.TargetPath='%TARGET%'; $sc.WorkingDirectory='%~dp0'; $sc.Description='研记智汇 一键启动'; $sc.Save()"

if exist "%SHORTCUT%" (
  echo.
  echo   已在桌面创建「研记智汇」图标。
  echo   以后双击桌面图标即可启动系统。
  echo.
) else (
  echo.
  echo   创建失败，请右键"一键启动.bat"选择"发送到 - 桌面快捷方式"。
  echo.
)
pause
