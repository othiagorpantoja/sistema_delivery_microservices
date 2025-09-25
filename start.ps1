Write-Host "🚀 Starting Sistema de Delivery Microservices..." -ForegroundColor Green

# Start services in order
Write-Host "🔧 Starting Eureka Server..." -ForegroundColor Yellow
docker-compose up -d eureka-server

Write-Host "⏳ Waiting for Eureka Server to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host "🔧 Starting User Service..." -ForegroundColor Yellow
docker-compose up -d user-service

Write-Host "⏳ Waiting for User Service to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 20

Write-Host "🔧 Starting Order Service..." -ForegroundColor Yellow
docker-compose up -d order-service

Write-Host "🔧 Starting Payment Service..." -ForegroundColor Yellow
docker-compose up -d payment-service

Write-Host "🔧 Starting Delivery Service..." -ForegroundColor Yellow
docker-compose up -d delivery-service

Write-Host "🔧 Starting Notification Service..." -ForegroundColor Yellow
docker-compose up -d notification-service

Write-Host "⏳ Waiting for all services to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host "🔧 Starting API Gateway..." -ForegroundColor Yellow
docker-compose up -d api-gateway

Write-Host "✅ All services started successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "🌐 Service URLs:" -ForegroundColor Cyan
Write-Host "   Eureka Dashboard: http://localhost:8761 (admin/admin123)" -ForegroundColor White
Write-Host "   API Gateway: http://localhost:8080" -ForegroundColor White
Write-Host "   User Service: http://localhost:8081" -ForegroundColor White
Write-Host "   Order Service: http://localhost:8082" -ForegroundColor White
Write-Host "   Payment Service: http://localhost:8083" -ForegroundColor White
Write-Host "   Delivery Service: http://localhost:8084" -ForegroundColor White
Write-Host "   Notification Service: http://localhost:8085" -ForegroundColor White
Write-Host ""
Write-Host "📊 Health Checks:" -ForegroundColor Cyan
Write-Host "   curl http://localhost:8080/api/users/health" -ForegroundColor White
Write-Host "   curl http://localhost:8080/api/orders/health" -ForegroundColor White
Write-Host "   curl http://localhost:8080/api/payments/health" -ForegroundColor White
Write-Host "   curl http://localhost:8080/api/deliveries/health" -ForegroundColor White
Write-Host "   curl http://localhost:8080/api/notifications/health" -ForegroundColor White
