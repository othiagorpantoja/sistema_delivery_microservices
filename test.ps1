Write-Host "🧪 Running Sistema de Delivery Microservices Tests..." -ForegroundColor Green

# Run tests for each service
Write-Host "🧪 Testing User Service..." -ForegroundColor Yellow
Set-Location user-service
mvn test
Set-Location ..

Write-Host "🧪 Testing Order Service..." -ForegroundColor Yellow
Set-Location order-service
mvn test
Set-Location ..

Write-Host "🧪 Testing Payment Service..." -ForegroundColor Yellow
Set-Location payment-service
mvn test
Set-Location ..

Write-Host "🧪 Testing Delivery Service..." -ForegroundColor Yellow
Set-Location delivery-service
mvn test
Set-Location ..

Write-Host "🧪 Testing Notification Service..." -ForegroundColor Yellow
Set-Location notification-service
mvn test
Set-Location ..

Write-Host "🧪 Testing API Gateway..." -ForegroundColor Yellow
Set-Location api-gateway
mvn test
Set-Location ..

Write-Host "✅ All tests completed!" -ForegroundColor Green
