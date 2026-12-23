@echo off
chcp 65001 >nul
title 课程智慧教学平台 - 前端开发服务 (端口5173)
cd /d "%~dp0frontend"
echo 正在启动前端开发服务...
echo 请先启动后端服务(start-backend.bat)
npm run dev
pause
