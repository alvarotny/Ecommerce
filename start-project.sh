#!/usr/bin/env bash
set -euo pipefail

echo "=========================================="
echo "  E-Commerce Platform - Docker Launcher"
echo "=========================================="

# Build images and start all services
echo ""
echo "[1/2] Building Docker images..."
docker compose build --no-cache

echo ""
echo "[2/2] Starting services..."
docker compose up -d

echo ""
echo "=========================================="
echo "  Services are starting up!"
echo "=========================================="
echo ""
echo "  Frontend:  http://localhost:5173"
echo "  Backend:   http://localhost:8080/api/v1/products"
echo "  Swagger:   http://localhost:8080/api/swagger-ui.html"
echo "  Database:  localhost:5432 (ecommerce)"
echo ""
echo "  Logs:      docker compose logs -f"
echo "  Stop:      docker compose down"
echo "=========================================="
