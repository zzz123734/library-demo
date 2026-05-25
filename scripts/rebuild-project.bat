@echo off
chcp 65001 >nul
echo 清理旧的编译产物（含 IDE 错误 class）...
if exist "%~dp0..\target" rd /s /q "%~dp0..\target"

echo.
echo 请在 Cursor/VS Code 中依次执行：
echo   1. Ctrl+Shift+P -^> Java: Clean Java Language Server Workspace
echo   2. Ctrl+Shift+P -^> Java: Force Java Compilation -^> Full
echo   3. 重新运行 LibraryApplication
echo.
pause
