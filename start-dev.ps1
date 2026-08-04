Write-Host "Starting Campus Lost & Found System..." -ForegroundColor Green
Write-Host ""

# 启动后端
Write-Host "[1/2] Starting Backend Server (Spring Boot on port 8081)..." -ForegroundColor Cyan
Start-Process -FilePath "cmd" -ArgumentList "/k cd /d E:\school\智慧校园综合服务平台\backend && mvn spring-boot:run" -WindowStyle Normal

# 等待后端启动
Start-Sleep -Seconds 10

# 启动前端
Write-Host "[2/2] Starting Frontend Server (Vite on port 5173)..." -ForegroundColor Cyan
Start-Process -FilePath "cmd" -ArgumentList "/k cd /d E:\school\智慧校园综合服务平台\frontend && npm run dev" -WindowStyle Normal

Write-Host ""
Write-Host "===============================================" -ForegroundColor Green
Write-Host "System Started Successfully!" -ForegroundColor Green
Write-Host "Backend: http://localhost:8081" -ForegroundColor Yellow
Write-Host "Frontend: http://localhost:5173" -ForegroundColor Yellow
Write-Host "===============================================" -ForegroundColor Green
