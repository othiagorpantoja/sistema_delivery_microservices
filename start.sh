#!/bin/bash

echo "🚀 Starting Sistema de Delivery Microservices..."

# Start services in order
echo "🔧 Starting Eureka Server..."
docker-compose up -d eureka-server

echo "⏳ Waiting for Eureka Server to start..."
sleep 30

echo "🔧 Starting User Service..."
docker-compose up -d user-service

echo "⏳ Waiting for User Service to start..."
sleep 20

echo "🔧 Starting Order Service..."
docker-compose up -d order-service

echo "🔧 Starting Payment Service..."
docker-compose up -d payment-service

echo "🔧 Starting Delivery Service..."
docker-compose up -d delivery-service

echo "🔧 Starting Notification Service..."
docker-compose up -d notification-service

echo "⏳ Waiting for all services to start..."
sleep 30

echo "🔧 Starting API Gateway..."
docker-compose up -d api-gateway

echo "✅ All services started successfully!"
echo ""
echo "🌐 Service URLs:"
echo "   Eureka Dashboard: http://localhost:8761 (admin/admin123)"
echo "   API Gateway: http://localhost:8080"
echo "   User Service: http://localhost:8081"
echo "   Order Service: http://localhost:8082"
echo "   Payment Service: http://localhost:8083"
echo "   Delivery Service: http://localhost:8084"
echo "   Notification Service: http://localhost:8085"
echo ""
echo "📊 Health Checks:"
echo "   curl http://localhost:8080/api/users/health"
echo "   curl http://localhost:8080/api/orders/health"
echo "   curl http://localhost:8080/api/payments/health"
echo "   curl http://localhost:8080/api/deliveries/health"
echo "   curl http://localhost:8080/api/notifications/health"
