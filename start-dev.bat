@echo off
echo Starting Campus Lost & Found System...
echo.

:: 启动后端（在新窗口）
echo [1/2] Starting Backend Server (Spring Boot on port 8081)...
start "Backend Server" cmd /k "cd /d E:\school\智慧校园综合服务平台\backend &amp;&amp; mvn spring-boot:run"

:: 等待后端启动
timeout /t 10 /nobreak

:: 启动前端
echo [2/2] Starting Frontend Server (Vite on port 5173)...
start "Frontend Server" cmd /k "cd /d E:\school\智慧校园综合服务平台\frontend &amp;&amp; npm run dev"

echo.
echo ===============================================
echo System Started Successfully!
echo Backend: http://localhost:8081
echo Frontend: http://localhost:5173
echo ===============================================
