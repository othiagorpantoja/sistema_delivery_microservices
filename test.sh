#!/bin/bash

echo "🧪 Running Sistema de Delivery Microservices Tests..."

# Run tests for each service
echo "🧪 Testing User Service..."
cd user-service && mvn test && cd ..

echo "🧪 Testing Order Service..."
cd order-service && mvn test && cd ..

echo "🧪 Testing Payment Service..."
cd payment-service && mvn test && cd ..

echo "🧪 Testing Delivery Service..."
cd delivery-service && mvn test && cd ..

echo "🧪 Testing Notification Service..."
cd notification-service && mvn test && cd ..

echo "🧪 Testing API Gateway..."
cd api-gateway && mvn test && cd ..

echo "✅ All tests completed!"
