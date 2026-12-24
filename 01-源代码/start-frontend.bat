@echo off
chcp 936 >nul
title 课程智慧教学平台 - 前端服务 (端口5173)
cd /d "%~dp0frontend"

where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未找到 Node.js，请先安装 Node 16 及以上版本。
    pause
    exit /b 1
)

rem 检查端口是否已被占用，说明前端已在运行
netstat -ano | findstr ":5173 " | findstr "LISTENING" >nul
if %errorlevel%==0 (
    echo [提示] 端口 5173 已被占用，前端可能已在运行。
    echo        请直接访问 http://localhost:5173
    pause
    exit /b 0
)

if not exist node_modules (
    echo 首次运行，正在安装前端依赖，约需1-2分钟...
    call npm install --no-audit --no-fund
)

echo 正在启动前端服务...
echo 请先启动后端 start-backend.bat，再访问 http://localhost:5173
call npm run dev
echo.
echo 前端已停止。按任意键关闭窗口...
pause
