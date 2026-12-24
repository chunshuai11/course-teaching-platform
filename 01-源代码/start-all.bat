@echo off
chcp 936 >nul
title 课程智慧教学平台 - 一键启动
echo ============================================
echo   课程智慧教学平台 一键启动
echo   后端: http://localhost:8080
echo   前端: http://localhost:5173  推荐访问
echo ============================================
echo.
echo 正在启动后端服务，新窗口...
start "课程平台-后端" cmd /c ""%~dp0start-backend.bat""
timeout /t 3 /nobreak >nul
echo 正在启动前端服务，新窗口...
start "课程平台-前端" cmd /c ""%~dp0start-frontend.bat""
echo.
echo 等待服务就绪，首次启动需更久...
timeout /t 15 /nobreak >nul
echo 正在打开浏览器...
start http://localhost:5173/
echo.
echo 若页面未打开：请查看课程平台-后端和课程平台-前端两个窗口的日志。
pause
