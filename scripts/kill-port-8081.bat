@echo off
chcp 65001 >nul
echo 查找占用 8081 端口的进程...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8081 ^| findstr LISTENING') do (
    echo 结束 PID=%%a
    taskkill /PID %%a /F
)
echo 完成。请重新启动 LibraryApplication。
pause
