#!/bin/sh
# ./foundry.sh start 启动 stop 停止 restart 重启 status 状态
AppName=foundry-app.jar

# JVM参数；自适应堆比例避免小内存机器启动失败/频繁 GC
# 本地开发可设置 FOUNDRY_FAST_START=true 以 C1 编译快速启动（生产勿开启），或 FOUNDRY_JVM_OPTS 自定义
if [ -n "$FOUNDRY_JVM_OPTS" ]; then
    JVM_OPTS="$FOUNDRY_JVM_OPTS"
elif [ "$FOUNDRY_FAST_START" = "true" ]; then
    JVM_OPTS="-Dname=$AppName -Duser.timezone=Asia/Shanghai -Xms512m -Xmx1g -XX:TieredStopAtLevel=1 -Djava.security.egd=file:/dev/./urandom"
else
    JVM_OPTS="-Dname=$AppName -Duser.timezone=Asia/Shanghai -XX:InitialRAMPercentage=25 -XX:MaxRAMPercentage=60 -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError -XX:+ExitOnOutOfMemoryError -XX:+DisableExplicitGC -Djava.security.egd=file:/dev/./urandom"
fi
APP_HOME=`pwd`
LOG_PATH=$APP_HOME/logs/$AppName.log

if [ "$1" = "" ];
then
    echo -e "\033[0;31m 未输入操作名 \033[0m  \033[0;34m {start|stop|restart|status} \033[0m"
    exit 1
fi

if [ "$AppName" = "" ];
then
    echo -e "\033[0;31m 未输入应用名 \033[0m"
    exit 1
fi

function start()
{
    PID=`ps -ef |grep java|grep $AppName|grep -v grep|awk '{print $2}'`

	if [ x"$PID" != x"" ]; then
	    echo "$AppName is running..."
	else
		mkdir -p "$APP_HOME/logs"
		nohup java $JVM_OPTS -jar $AppName >> "$LOG_PATH" 2>&1 &
		echo "Start $AppName success..."
	fi
}

function stop()
{
    echo "Stop $AppName"

	PID=""
	query(){
		PID=`ps -ef |grep java|grep $AppName|grep -v grep|awk '{print $2}'`
	}

	query
	if [ x"$PID" != x"" ]; then
		kill -TERM $PID
		echo "$AppName (pid:$PID) exiting..."
		while [ x"$PID" != x"" ]
		do
			sleep 1
			query
		done
		echo "$AppName exited."
	else
		echo "$AppName already stopped."
	fi
}

function restart()
{
    stop
    sleep 2
    start
}

function status()
{
    PID=`ps -ef |grep java|grep $AppName|grep -v grep|wc -l`
    if [ $PID != 0 ];then
        echo "$AppName is running..."
    else
        echo "$AppName is not running..."
    fi
}

case $1 in
    start)
    start;;
    stop)
    stop;;
    restart)
    restart;;
    status)
    status;;
    *)

esac
