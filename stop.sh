#!/bin/bash

echo "🛑 Stopping Sistema de Delivery Microservices..."

# Stop all services
docker-compose down

echo "🧹 Cleaning up..."
docker-compose down --volumes --remove-orphans

echo "✅ All services stopped and cleaned up!"
