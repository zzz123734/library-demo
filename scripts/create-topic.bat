@echo off
REM 在 RocketMQ 安装目录下执行，或已将 mqadmin 加入 PATH
REM 创建借阅通知 Topic

set "ROCKETMQ_HOME=E:\AI\rocketmq\rocketmq-all-5.5.0-bin-release\rocketmq-all-5.5.0-bin-release"
set NAMESRV=127.0.0.1:9876
set TOPIC=library-borrow-topic
set CLUSTER=DefaultCluster

echo Creating topic %TOPIC% on %NAMESRV% ...
cd /d "%ROCKETMQ_HOME%\bin"
call mqadmin.cmd updateTopic -n %NAMESRV% -t %TOPIC% -c %CLUSTER%
if %ERRORLEVEL% EQU 0 (
    echo Topic created successfully.
) else (
    echo Failed. If using Docker RocketMQ, run:
    echo   docker exec -it rmqbroker sh mqadmin updateTopic -n 127.0.0.1:9876 -t %TOPIC% -c %CLUSTER%
)
pause
