@echo off

rem jar平级目录
set AppName=foundry-app.jar

rem JVM参数；自适应堆比例避免小内存机器启动失败/频繁 GC
rem 本地开发可设置 FOUNDRY_FAST_START=true 以 C1 编译快速启动（生产勿开启），或 FOUNDRY_JVM_OPTS 自定义
if defined FOUNDRY_JVM_OPTS (
    set JVM_OPTS=%FOUNDRY_JVM_OPTS%
) else if "%FOUNDRY_FAST_START%"=="true" (
    set JVM_OPTS="-Dname=%AppName% -Duser.timezone=Asia/Shanghai -Xms512m -Xmx1g -XX:TieredStopAtLevel=1 -Djava.security.egd=file:/dev/./urandom"
) else (
    set JVM_OPTS="-Dname=%AppName% -Duser.timezone=Asia/Shanghai -XX:InitialRAMPercentage=25 -XX:MaxRAMPercentage=60 -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError -XX:+ExitOnOutOfMemoryError -XX:+DisableExplicitGC -Djava.security.egd=file:/dev/./urandom"
)


ECHO.
	ECHO.  [1] 启动%AppName%
	ECHO.  [2] 关闭%AppName%
	ECHO.  [3] 重启%AppName%
	ECHO.  [4] 启动状态 %AppName%
	ECHO.  [5] 退 出
ECHO.

ECHO.请输入选择项目的序号:
set /p ID=
	IF "%id%"=="1" GOTO start
	IF "%id%"=="2" GOTO stop
	IF "%id%"=="3" GOTO restart
	IF "%id%"=="4" GOTO status
	IF "%id%"=="5" EXIT
PAUSE
:start
    for /f "usebackq tokens=1-2" %%a in (`jps -l ^| findstr %AppName%`) do (
		set pid=%%a
		set image_name=%%b
	)
	if  defined pid (
		echo %%is running
		PAUSE
	)

start javaw %JVM_OPTS% -jar %AppName%

echo  starting……
echo  Start %AppName% success...
goto:eof

rem 函数stop通过jps命令查找pid并结束进程
:stop
	for /f "usebackq tokens=1-2" %%a in (`jps -l ^| findstr %AppName%`) do (
		set pid=%%a
		set image_name=%%b
	)
	if not defined pid (echo process %AppName% does not exists) else (
		echo prepare to kill %image_name%
		echo start kill %pid% ...
		rem 根据进程ID，kill进程
		taskkill /f /pid %pid%
	)
goto:eof
:restart
	call :stop
    call :start
goto:eof
:status
	for /f "usebackq tokens=1-2" %%a in (`jps -l ^| findstr %AppName%`) do (
		set pid=%%a
		set image_name=%%b
	)
	if not defined pid (echo process %AppName% is dead ) else (
		echo %image_name% is running
	)
goto:eof
