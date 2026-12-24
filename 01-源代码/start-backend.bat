@echo off
chcp 936 >nul
title 课程智慧教学平台 - 后端服务 (端口8080)
cd /d "%~dp0backend"

rem 自动探测 JDK
if not defined JAVA_HOME set "JAVA_HOME=C:\Program Files\Java\jdk1.8.0_121"
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [错误] 未找到 JDK。请安装 JDK 8 后，编辑本脚本修改 JAVA_HOME 路径。
    pause
    exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"

rem 检查端口是否已被占用，说明后端已在运行
netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul
if %errorlevel%==0 (
    echo [提示] 端口 8080 已被占用，后端可能已在运行。
    echo        请直接访问 http://localhost:8080
    pause
    exit /b 0
)

echo 正在启动后端服务，首次运行需联网下载依赖，请耐心等待...
echo 提示：请确保 MySQL 服务已启动，账号密码见 backend\src\main\resources\application.yml
call mvn spring-boot:run
echo.
echo 后端已停止。按任意键关闭窗口...
pause
