@echo off
chcp 65001 >nul
REM RocketMQ 一键启动（Windows）
REM 用法：双击运行，会打开 NameServer 和 Broker 两个窗口

set "JAVA_HOME=C:\Program Files\Java\jdk.java17.0.2"
set "ROCKETMQ_HOME=E:\AI\rocketmq\rocketmq-all-5.5.0-bin-release\rocketmq-all-5.5.0-bin-release"
set "PATH=%JAVA_HOME%\bin;%ROCKETMQ_HOME%\bin;%PATH%"

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [错误] 未找到 JDK，请修改本脚本中的 JAVA_HOME 路径
    echo 当前 JAVA_HOME=%JAVA_HOME%
    pause
    exit /b 1
)

if not exist "%ROCKETMQ_HOME%\bin\mqnamesrv.cmd" (
    echo [错误] 未找到 RocketMQ，请修改本脚本中的 ROCKETMQ_HOME 路径
    echo 当前 ROCKETMQ_HOME=%ROCKETMQ_HOME%
    pause
    exit /b 1
)

echo JAVA_HOME=%JAVA_HOME%
echo ROCKETMQ_HOME=%ROCKETMQ_HOME%
echo.
echo 即将启动 NameServer 和 Broker，请勿关闭弹出的两个窗口...
echo.

start "RocketMQ-NameServer" cmd /k "set JAVA_HOME=%JAVA_HOME%&& set ROCKETMQ_HOME=%ROCKETMQ_HOME%&& cd /d %ROCKETMQ_HOME%\bin&& mqnamesrv.cmd"

timeout /t 3 /nobreak >nul

start "RocketMQ-Broker" cmd /k "set JAVA_HOME=%JAVA_HOME%&& set ROCKETMQ_HOME=%ROCKETMQ_HOME%&& cd /d %ROCKETMQ_HOME%\bin&& mqbroker.cmd -n 127.0.0.1:9876 -c ..\conf\broker.conf"

echo.
echo 已启动。等待几秒后可在新窗口查看是否 boot success。
echo 验证命令（可选）：
echo   cd /d %ROCKETMQ_HOME%\bin
echo   mqadmin.cmd clusterList -n 127.0.0.1:9876
pause
