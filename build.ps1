Write-Host "🚀 Building Sistema de Delivery Microservices..." -ForegroundColor Green

# Build all microservices
Write-Host "📦 Building Eureka Server..." -ForegroundColor Yellow
Set-Location eureka-server
mvn clean package -DskipTests
Set-Location ..

Write-Host "📦 Building API Gateway..." -ForegroundColor Yellow
Set-Location api-gateway
mvn clean package -DskipTests
Set-Location ..

Write-Host "📦 Building User Service..." -ForegroundColor Yellow
Set-Location user-service
mvn clean package -DskipTests
Set-Location ..

Write-Host "📦 Building Order Service..." -ForegroundColor Yellow
Set-Location order-service
mvn clean package -DskipTests
Set-Location ..

Write-Host "📦 Building Payment Service..." -ForegroundColor Yellow
Set-Location payment-service
mvn clean package -DskipTests
Set-Location ..

Write-Host "📦 Building Delivery Service..." -ForegroundColor Yellow
Set-Location delivery-service
mvn clean package -DskipTests
Set-Location ..

Write-Host "📦 Building Notification Service..." -ForegroundColor Yellow
Set-Location notification-service
mvn clean package -DskipTests
Set-Location ..

Write-Host "✅ All services built successfully!" -ForegroundColor Green
Write-Host "🐳 Building Docker images..." -ForegroundColor Yellow

# Build Docker images
docker-compose build

Write-Host "🎉 Build completed! Use 'docker-compose up' to start all services." -ForegroundColor Green
