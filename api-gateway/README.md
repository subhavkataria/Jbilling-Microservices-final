# API Gateway Documentation

## Overview
Spring Cloud Gateway provides unified entry point for all microservices with routing, circuit breaking, and CORS handling.

## Architecture
```
┌─────────────────────────────────────────────────────┐
│              Angular Frontend (Port 4200)            │
└─────────────────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────┐
│           API Gateway (Port 8080)                    │
│  - Routing                                           │
│  - Circuit Breaker                                   │
│  - CORS                                              │
│  - Retry Logic                                       │
└─────────────────────────────────────────────────────┘
                        │
        ┌───────────────┴───────────────┐
        │                               │
        ▼                               ▼
┌───────────────┐              ┌────────────────┐
│   Customer    │              │    Product     │
│   Service     │              │    Catalog     │
│  Port: 8081   │              │   Port: 8082   │
└───────────────┘              └────────────────┘
```

## Features

### 1. Routing
Routes requests to appropriate microservices based on path:
- `/api/v1/customers/**` → Customer Service (8081)
- `/api/v1/contacts/**` → Customer Service (8081)
- `/api/v1/products/**` → Product Catalog Service (8082)

### 2. Circuit Breaker
Protects services from cascading failures:
- Sliding window: 10 requests
- Failure threshold: 50%
- Open state duration: 10 seconds
- Fallback endpoints available

### 3. CORS
Centralized CORS configuration:
- Allowed origins: http://localhost:4200 (dev), * (prod)
- Allowed methods: GET, POST, PUT, DELETE, OPTIONS
- Allowed headers: All

### 4. Retry Logic
Automatic retry on failures:
- Max retries: 3
- Retry on: BAD_GATEWAY status

## Endpoints

### Gateway Management
- `GET http://localhost:8080/actuator/health` - Health check
- `GET http://localhost:8080/actuator/gateway/routes` - View all routes
- `GET http://localhost:8080/actuator/metrics` - Gateway metrics

### Proxied Endpoints

#### Customer Service (via Gateway)
- `GET http://localhost:8080/api/v1/customers`
- `GET http://localhost:8080/api/v1/customers/{id}`
- `POST http://localhost:8080/api/v1/customers`
- `PUT http://localhost:8080/api/v1/customers/{id}`
- `DELETE http://localhost:8080/api/v1/customers/{id}`
- `GET http://localhost:8080/api/v1/contacts/customer/{userId}`

#### Product Catalog Service (via Gateway)
- `GET http://localhost:8080/api/v1/products`
- `GET http://localhost:8080/api/v1/products/{id}`
- `POST http://localhost:8080/api/v1/products`
- `PUT http://localhost:8080/api/v1/products/{id}`
- `DELETE http://localhost:8080/api/v1/products/{id}`
- `GET http://localhost:8080/api/v1/products/{id}/prices`

## Local Development

### Start Services
```bash
# Terminal 1 - Customer Service
cd services/customer-service
mvn spring-boot:run

# Terminal 2 - Product Catalog Service
cd services/product-catalog-service
mvn spring-boot:run

# Terminal 3 - API Gateway
cd services/api-gateway
mvn spring-boot:run

# Terminal 4 - Angular Frontend
cd frontend/customer-app
npm start
```

### Access Points
- **API Gateway:** http://localhost:8080
- **Customer Service (direct):** http://localhost:8081
- **Product Catalog (direct):** http://localhost:8082
- **Angular App:** http://localhost:4200

## Testing

### Test Gateway Routing
```bash
# Test customer service through gateway
curl http://localhost:8080/api/v1/customers

# Test product service through gateway
curl http://localhost:8080/api/v1/products

# View active routes
curl http://localhost:8080/actuator/gateway/routes
```

### Test Circuit Breaker
```bash
# Stop customer service
# Then call customer endpoint
curl http://localhost:8080/api/v1/customers
# Should return fallback response after threshold
```

## AWS Deployment

### Architecture
```
┌─────────────────────────────────────────────────────┐
│         Application Load Balancer (ALB)             │
│              Port 80 → Target Group                 │
└─────────────────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────┐
│         API Gateway (ECS Fargate)                    │
│              Port 8080                               │
└─────────────────────────────────────────────────────┘
                        │
        ┌───────────────┴───────────────┐
        │                               │
        ▼                               ▼
┌───────────────┐              ┌────────────────┐
│   Customer    │              │    Product     │
│   Service     │              │    Catalog     │
│ (ECS Fargate) │              │  (ECS Fargate) │
└───────────────┘              └────────────────┘
```

### Deploy to AWS
```bash
# Create ECR repository
aws ecr create-repository --repository-name api-gateway --region us-east-1

# Build and push
cd services/api-gateway
docker build -t api-gateway:latest .
docker tag api-gateway:latest <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/api-gateway:latest
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com
docker push <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/api-gateway:latest

# Register task definition
aws ecs register-task-definition --cli-input-json file://aws-deployment/api-gateway/task-definition.json

# Create service
aws ecs create-service \
  --cluster jbilling-cluster \
  --service-name api-gateway \
  --task-definition api-gateway \
  --desired-count 2 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[<SUBNET_1>,<SUBNET_2>],securityGroups=[<SG>]}" \
  --load-balancers targetGroupArn=<TG_ARN>,containerName=api-gateway,containerPort=8080
```

### Service Discovery (AWS Cloud Map)
For production, use AWS Cloud Map for service discovery:
```bash
# Create namespace
aws servicediscovery create-private-dns-namespace \
  --name jbilling.local \
  --vpc <VPC_ID>

# Services auto-register with Cloud Map
# Gateway uses: http://customer-service.jbilling.local:8081
```

## Configuration

### Local (application.yml)
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: customer-service
          uri: http://localhost:8081
        - id: product-catalog-service
          uri: http://localhost:8082
```

### AWS (application-aws.yml)
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: customer-service
          uri: http://customer-service.jbilling.local:8081
        - id: product-catalog-service
          uri: http://product-catalog-service.jbilling.local:8082
```

## Monitoring

### Health Check
```bash
curl http://localhost:8080/actuator/health
```

Response:
```json
{
  "status": "UP",
  "components": {
    "circuitBreakers": {
      "status": "UP"
    },
    "gateway": {
      "status": "UP"
    }
  }
}
```

### View Routes
```bash
curl http://localhost:8080/actuator/gateway/routes | jq
```

### Metrics
```bash
curl http://localhost:8080/actuator/metrics/gateway.requests
```

## Circuit Breaker States

### CLOSED (Normal)
- All requests pass through
- Monitoring failure rate

### OPEN (Service Down)
- Requests fail fast
- Returns fallback response
- Waits 10 seconds before retry

### HALF_OPEN (Testing)
- Allows limited requests
- Tests if service recovered
- Transitions to CLOSED or OPEN

## Troubleshooting

### Gateway won't start
```bash
# Check if ports are available
netstat -an | findstr 8080

# Check logs
mvn spring-boot:run
```

### Routes not working
```bash
# Verify routes are registered
curl http://localhost:8080/actuator/gateway/routes

# Check service connectivity
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

### CORS errors
```bash
# Verify CORS configuration
curl -H "Origin: http://localhost:4200" \
     -H "Access-Control-Request-Method: GET" \
     -X OPTIONS \
     http://localhost:8080/api/v1/customers
```

## Benefits

1. **Single Entry Point** - One URL for all services
2. **Circuit Breaking** - Prevents cascading failures
3. **Retry Logic** - Automatic retry on transient failures
4. **CORS Handling** - Centralized CORS configuration
5. **Load Balancing** - Distributes traffic across instances
6. **Monitoring** - Centralized metrics and logging
7. **Security** - Single point for authentication/authorization

## Next Steps

1. Add authentication (JWT/OAuth2)
2. Add rate limiting
3. Add request/response logging
4. Add API versioning
5. Add caching
6. Add request transformation
