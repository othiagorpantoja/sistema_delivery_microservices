#!/bin/bash

echo "🚀 Building Sistema de Delivery Microservices..."

# Build all microservices
echo "📦 Building Eureka Server..."
cd eureka-server && mvn clean package -DskipTests && cd ..

echo "📦 Building API Gateway..."
cd api-gateway && mvn clean package -DskipTests && cd ..

echo "📦 Building User Service..."
cd user-service && mvn clean package -DskipTests && cd ..

echo "📦 Building Order Service..."
cd order-service && mvn clean package -DskipTests && cd ..

echo "📦 Building Payment Service..."
cd payment-service && mvn clean package -DskipTests && cd ..

echo "📦 Building Delivery Service..."
cd delivery-service && mvn clean package -DskipTests && cd ..

echo "📦 Building Notification Service..."
cd notification-service && mvn clean package -DskipTests && cd ..

echo "✅ All services built successfully!"
echo "🐳 Building Docker images..."

# Build Docker images
docker-compose build

echo "🎉 Build completed! Use 'docker-compose up' to start all services."
