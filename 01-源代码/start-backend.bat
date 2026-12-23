@echo off
chcp 65001 >nul
title 课程智慧教学平台 - 后端服务 (端口8080)
cd /d "%~dp0backend"
echo 正在启动后端服务...
echo 请确保 MySQL 服务已启动(默认 root/12345678)
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_121
mvn spring-boot:run
pause
