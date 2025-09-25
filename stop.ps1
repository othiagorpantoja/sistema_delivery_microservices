Write-Host "🛑 Stopping Sistema de Delivery Microservices..." -ForegroundColor Red

# Stop all services
docker-compose down

Write-Host "🧹 Cleaning up..." -ForegroundColor Yellow
docker-compose down --volumes --remove-orphans

Write-Host "✅ All services stopped and cleaned up!" -ForegroundColor Green
