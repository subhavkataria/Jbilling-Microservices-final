# Phase 1: Customer & Product Catalog Microservices

## Overview
Extracted microservices from legacy jBilling monolith, maintaining 100% feature parity with existing database schema.

## Services

### 0. API Gateway (Port 8080)
**Purpose:** Unified entry point for all microservices

**Features:**
- Route requests to appropriate services
- Circuit breaker pattern
- CORS handling
- Retry logic
- Health monitoring

**Endpoints:**
- All customer and product endpoints proxied through gateway
- `GET /actuator/gateway/routes` - View all routes
- `GET /actuator/health` - Gateway health

### 1. Customer Service (Port 8081)
**Extracted from:** `com.sapienter.jbilling.server.user`

**Endpoints:**
- `GET /api/v1/customers` - List all customers
- `GET /api/v1/customers/{id}` - Get customer by ID
- `POST /api/v1/customers` - Create customer
- `PUT /api/v1/customers/{id}` - Update customer
- `DELETE /api/v1/customers/{id}` - Soft delete customer
- `GET /api/v1/customers/entity/{entityId}` - Get customers by entity
- `GET /api/v1/contacts/customer/{userId}` - Get contacts for customer
- `POST /api/v1/contacts` - Create contact
- `PUT /api/v1/contacts/{id}` - Update contact

**Database Tables:**
- `base_user` → Customer entity
- `contact` → Contact entity

### 2. Product Catalog Service (Port 8082)
**Extracted from:** `com.sapienter.jbilling.server.item`

**Endpoints:**
- `GET /api/v1/products` - List all products
- `GET /api/v1/products/{id}` - Get product by ID
- `POST /api/v1/products` - Create product
- `PUT /api/v1/products/{id}` - Update product
- `DELETE /api/v1/products/{id}` - Soft delete product
- `GET /api/v1/products/entity/{entityId}` - Get products by entity
- `GET /api/v1/products/{id}/prices` - Get product prices

**Database Tables:**
- `item` → Product entity
- `item_price` → ItemPrice entity

## Technology Stack
- **Java:** 21
- **Framework:** Spring Boot 3.2.0, Spring Cloud Gateway
- **Database:** PostgreSQL (legacy jBilling database)
- **Frontend:** Angular 17
- **Build:** Maven
- **Deployment:** AWS ECS Fargate

## Local Development

### Prerequisites
- Java 21
- Maven 3.8+
- PostgreSQL (existing jBilling database)
- Node.js 18+

### Run API Gateway
```bash
cd services/api-gateway
mvn spring-boot:run
```
Access: http://localhost:8080

### Run Customer Service
```bash
cd services/customer-service
mvn spring-boot:run
```
Access: http://localhost:8081

### Run Product Catalog Service
```bash
cd services/product-catalog-service
mvn spring-boot:run
```
Access: http://localhost:8082

### Run Angular Frontend
```bash
cd frontend/customer-app
npm install
npm start
```
Access: http://localhost:4200

## Database Configuration

Update `application.yml` in each service:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/jbilling
    username: jbilling
    password: your_password
```

## Docker Build

### Customer Service
```bash
cd services/customer-service
docker build -t customer-service:latest .
docker run -p 8081:8081 customer-service:latest
```

### Product Catalog Service
```bash
cd services/product-catalog-service
docker build -t product-catalog-service:latest .
docker run -p 8082:8082 product-catalog-service:latest
```

## AWS Deployment

See [DEPLOYMENT_GUIDE.md](./aws-deployment/DEPLOYMENT_GUIDE.md) for complete AWS deployment instructions.

Quick deploy:
```bash
cd aws-deployment
chmod +x deploy.sh
./deploy.sh
```

## API Testing

### Via API Gateway (Recommended)
```bash
# Get all customers
curl http://localhost:8080/api/v1/customers

# Get customer by ID
curl http://localhost:8080/api/v1/customers/1

# Get all products
curl http://localhost:8080/api/v1/products

# Get product by ID
curl http://localhost:8080/api/v1/products/1
```

### Direct Service Access (Development Only)

#### Customer Service
```bash
# Get all customers
curl http://localhost:8081/api/v1/customers

# Get customer by ID
curl http://localhost:8081/api/v1/customers/1

# Create customer
curl -X POST http://localhost:8081/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{
    "entityId": 1,
    "userName": "testuser",
    "languageId": 1,
    "statusId": 1,
    "subscriberStatus": 1,
    "currencyId": 1,
    "userTypeId": 1,
    "mainRoleId": 5
  }'
```

### Product Catalog Service
```bash
# Get all products
curl http://localhost:8082/api/v1/products

# Get product by ID
curl http://localhost:8082/api/v1/products/1

# Create product
curl -X POST http://localhost:8082/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "internalNumber": "PROD-001",
    "entityId": 1,
    "hasDecimals": 0,
    "priceManual": 0,
    "glCode": "4000",
    "standardAvailability": 1,
    "assetManagementEnabled": 0,
    "global": false
  }'
```

## Business Logic Extracted

### Customer Service
- Customer CRUD operations (from UserBL.java)
- Contact management (from ContactBL.java)
- Customer hierarchy support
- Soft delete functionality
- Entity-based filtering

### Product Catalog Service
- Product CRUD operations (from ItemBL.java)
- Pricing management (from PricingBL.java)
- Product availability logic
- Entity-based filtering
- Soft delete functionality

## Migration Notes

### Database Schema
- **No changes** to existing database schema
- Services use existing tables directly
- Soft delete pattern maintained (deleted=0/1)
- All foreign key relationships preserved

### Compatibility
- APIs designed for backward compatibility
- Legacy system can run in parallel
- Gradual traffic migration supported
- Rollback capability maintained

## Monitoring

### Health Checks
- Customer Service: http://localhost:8081/actuator/health
- Product Catalog: http://localhost:8082/actuator/health

### Metrics
- Customer Service: http://localhost:8081/actuator/metrics
- Product Catalog: http://localhost:8082/actuator/metrics

## Next Steps (Phase 2)

1. Extract Order Service
2. Extract Billing Service
3. Extract Payment Service
4. Implement event streaming (Kafka)
5. Add caching layer (Redis)
6. Implement API Gateway

## Project Structure
```
jbilling-microservices-new/
├── services/
│   ├── api-gateway/
│   │   ├── src/main/java/com/jbilling/gateway/
│   │   │   ├── ApiGatewayApplication.java
│   │   │   └── FallbackController.java
│   │   ├── src/main/resources/
│   │   │   ├── application.yml
│   │   │   └── application-aws.yml
│   │   ├── pom.xml
│   │   ├── Dockerfile
│   │   └── README.md
│   ├── customer-service/
│   │   ├── src/main/java/com/jbilling/customer/
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── repository/      # Data access
│   │   │   ├── service/         # Business logic
│   │   │   ├── controller/      # REST APIs
│   │   │   └── dto/             # Data transfer objects
│   │   ├── pom.xml
│   │   └── Dockerfile
│   └── product-catalog-service/
│       ├── src/main/java/com/jbilling/catalog/
│       │   ├── entity/
│       │   ├── repository/
│       │   ├── service/
│       │   ├── controller/
│       │   └── dto/
│       ├── pom.xml
│       └── Dockerfile
├── frontend/
│   └── customer-app/
│       ├── src/app/
│       │   ├── customer.service.ts
│       │   ├── product.service.ts
│       │   ├── customer-list.component.ts
│       │   └── product-list.component.ts
│       └── package.json
├── aws-deployment/
│   ├── customer-service/
│   │   └── task-definition.json
│   ├── product-catalog-service/
│   │   └── task-definition.json
│   ├── deploy.sh
│   └── DEPLOYMENT_GUIDE.md
└── docs/
    └── (architecture documentation)
```

## Support
For issues or questions, refer to the architecture documentation in `/docs` folder.
