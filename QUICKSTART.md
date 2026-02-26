# Quick Start Guide - Phase 1 with API Gateway

## Architecture Overview
```
Angular (4200) → API Gateway (8080) → Customer Service (8081)
                                    → Product Catalog (8082)
```

## Prerequisites
- Java 21
- Maven 3.8+
- Node.js 18+
- PostgreSQL with jBilling database

## Step 1: Start Backend Services

### Terminal 1 - Customer Service
```bash
cd services/customer-service
mvn spring-boot:run
```
Wait for: "Started CustomerServiceApplication"

### Terminal 2 - Product Catalog Service
```bash
cd services/product-catalog-service
mvn spring-boot:run
```
Wait for: "Started ProductCatalogServiceApplication"

### Terminal 3 - API Gateway
```bash
cd services/api-gateway
mvn spring-boot:run
```
Wait for: "Started ApiGatewayApplication"

## Step 2: Verify Services

### Check Health
```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Customer Service
curl http://localhost:8081/actuator/health

# Product Catalog
curl http://localhost:8082/actuator/health
```

### View Gateway Routes
```bash
curl http://localhost:8080/actuator/gateway/routes
```

## Step 3: Test APIs

### Via API Gateway (Recommended)
```bash
# List customers
curl http://localhost:8080/api/v1/customers

# List products
curl http://localhost:8080/api/v1/products
```

## Step 4: Start Frontend

### Terminal 4 - Angular App
```bash
cd frontend/customer-app
npm install
npm start
```

Access: http://localhost:4200

## Troubleshooting

### Port Already in Use
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

### Database Connection Error
Update `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/jbilling
    username: your_username
    password: your_password
```

### Gateway Can't Reach Services
Verify services are running:
```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

## API Endpoints

### All requests go through API Gateway (Port 8080)

#### Customers
- `GET /api/v1/customers` - List all
- `GET /api/v1/customers/{id}` - Get by ID
- `POST /api/v1/customers` - Create
- `PUT /api/v1/customers/{id}` - Update
- `DELETE /api/v1/customers/{id}` - Delete

#### Products
- `GET /api/v1/products` - List all
- `GET /api/v1/products/{id}` - Get by ID
- `POST /api/v1/products` - Create
- `PUT /api/v1/products/{id}` - Update
- `DELETE /api/v1/products/{id}` - Delete
- `GET /api/v1/products/{id}/prices` - Get prices

## Testing Circuit Breaker

### Stop Customer Service
```bash
# Stop the customer service (Ctrl+C in Terminal 1)
```

### Call Customer Endpoint
```bash
curl http://localhost:8080/api/v1/customers
```

After 10 failed requests, circuit opens and returns fallback:
```json
{
  "error": "Customer service is temporarily unavailable"
}
```

## Docker Deployment

### Build Images
```bash
# API Gateway
cd services/api-gateway
docker build -t api-gateway:latest .

# Customer Service
cd ../customer-service
docker build -t customer-service:latest .

# Product Catalog
cd ../product-catalog-service
docker build -t product-catalog-service:latest .
```

### Run with Docker
```bash
# Create network
docker network create jbilling-network

# Run services
docker run -d --name customer-service --network jbilling-network -p 8081:8081 customer-service:latest
docker run -d --name product-catalog --network jbilling-network -p 8082:8082 product-catalog-service:latest
docker run -d --name api-gateway --network jbilling-network -p 8080:8080 api-gateway:latest
```

## AWS Deployment

See [AWS Deployment Guide](../aws-deployment/DEPLOYMENT_GUIDE.md)

Quick deploy:
```bash
cd aws-deployment
chmod +x deploy.sh
./deploy.sh
```

## Monitoring

### Gateway Metrics
```bash
curl http://localhost:8080/actuator/metrics/gateway.requests
```

### Service Health
```bash
# All services
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

## Next Steps

1. ✅ API Gateway running
2. ✅ Customer Service running
3. ✅ Product Catalog running
4. ✅ Angular frontend connected
5. ⏳ Add authentication (JWT)
6. ⏳ Add rate limiting
7. ⏳ Deploy to AWS

## Support

- API Gateway Docs: `services/api-gateway/README.md`
- Phase 1 Docs: `PHASE1_README.md`
- Full Architecture: `docs/MICROSERVICES_ARCHITECTURE.md`
