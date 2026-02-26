# Phase 1 Architecture with API Gateway

## Complete Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                     Angular Frontend                             │
│                    http://localhost:4200                         │
│                                                                  │
│  Components:                                                     │
│  - CustomerListComponent                                         │
│  - ProductListComponent                                          │
│                                                                  │
│  Services:                                                       │
│  - CustomerService → http://localhost:8080/api/v1/customers     │
│  - ProductService  → http://localhost:8080/api/v1/products      │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ HTTP Requests
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    API Gateway (Port 8080)                       │
│              Spring Cloud Gateway + Java 21                      │
│                                                                  │
│  Features:                                                       │
│  ✓ Path-based Routing                                           │
│  ✓ Circuit Breaker (Resilience4j)                               │
│  ✓ CORS Handling                                                │
│  ✓ Retry Logic (3 attempts)                                     │
│  ✓ Health Monitoring                                            │
│  ✓ Fallback Responses                                           │
│                                                                  │
│  Routes:                                                         │
│  /api/v1/customers/** → Customer Service                        │
│  /api/v1/contacts/**  → Customer Service                        │
│  /api/v1/products/**  → Product Catalog                         │
└─────────────────────────────────────────────────────────────────┘
                              │
                ┌─────────────┴─────────────┐
                │                           │
                ▼                           ▼
┌───────────────────────────┐   ┌───────────────────────────┐
│   Customer Service        │   │  Product Catalog Service  │
│   Port: 8081              │   │  Port: 8082               │
│   Java 21 + Spring Boot   │   │  Java 21 + Spring Boot    │
│                           │   │                           │
│  Endpoints:               │   │  Endpoints:               │
│  - GET /customers         │   │  - GET /products          │
│  - POST /customers        │   │  - POST /products         │
│  - PUT /customers/{id}    │   │  - PUT /products/{id}     │
│  - DELETE /customers/{id} │   │  - DELETE /products/{id}  │
│  - GET /contacts          │   │  - GET /products/{id}/    │
│                           │   │    prices                 │
│  Business Logic:          │   │                           │
│  - Customer CRUD          │   │  Business Logic:          │
│  - Contact Management     │   │  - Product CRUD           │
│  - Hierarchy Support      │   │  - Pricing Management     │
│  - Soft Delete            │   │  - Soft Delete            │
└───────────────────────────┘   └───────────────────────────┘
                │                           │
                └─────────────┬─────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│              PostgreSQL Database (Legacy jBilling)               │
│                                                                  │
│  Tables:                                                         │
│  - base_user (Customer entity)                                  │
│  - contact (Contact entity)                                     │
│  - item (Product entity)                                        │
│  - item_price (Pricing entity)                                  │
│                                                                  │
│  Note: No schema changes - using existing legacy tables         │
└─────────────────────────────────────────────────────────────────┘
```

## Request Flow

### Example: Get All Customers

```
1. Angular App
   └─> GET http://localhost:8080/api/v1/customers
       │
2. API Gateway (8080)
   ├─> Route matching: /api/v1/customers/** → Customer Service
   ├─> Circuit Breaker: Check if circuit is CLOSED
   ├─> CORS: Add CORS headers
   └─> Forward to: http://localhost:8081/api/v1/customers
       │
3. Customer Service (8081)
   ├─> CustomerController.getAllCustomers()
   ├─> CustomerService.getAllCustomers()
   ├─> CustomerRepository.findAllActive()
   └─> Query: SELECT * FROM base_user WHERE deleted = 0
       │
4. PostgreSQL Database
   └─> Return customer records
       │
5. Response Flow (reverse)
   PostgreSQL → Customer Service → API Gateway → Angular
```

## Circuit Breaker Flow

### Normal Operation (Circuit CLOSED)
```
Request → API Gateway → Service → Response
         (Circuit CLOSED)
```

### Service Failure (Circuit OPEN)
```
Request → API Gateway → Circuit OPEN → Fallback Response
         (After 50% failure rate)
         
Fallback: {
  "error": "Service temporarily unavailable"
}
```

### Recovery (Circuit HALF_OPEN)
```
Request → API Gateway → Test Request → Service
         (After 10 seconds)
         
If Success: Circuit → CLOSED
If Failure: Circuit → OPEN (10 more seconds)
```

## AWS Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                  CloudFront Distribution                         │
│                  (Angular Static Files)                          │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│              Application Load Balancer (ALB)                     │
│                      Port 80/443                                 │
│                                                                  │
│  Listener Rules:                                                 │
│  - /* → API Gateway Target Group                                │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    API Gateway Service                           │
│                    (ECS Fargate - 2 tasks)                       │
│                    Port 8080                                     │
│                                                                  │
│  Service Discovery: api-gateway.jbilling.local                  │
└─────────────────────────────────────────────────────────────────┘
                              │
                ┌─────────────┴─────────────┐
                │                           │
                ▼                           ▼
┌───────────────────────────┐   ┌───────────────────────────┐
│   Customer Service        │   │  Product Catalog Service  │
│   (ECS Fargate - 2 tasks) │   │  (ECS Fargate - 2 tasks)  │
│   Port 8081               │   │  Port 8082                │
│                           │   │                           │
│  Service Discovery:       │   │  Service Discovery:       │
│  customer-service.        │   │  product-catalog.         │
│  jbilling.local           │   │  jbilling.local           │
└───────────────────────────┘   └───────────────────────────┘
                │                           │
                └─────────────┬─────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    RDS PostgreSQL                                │
│                    (Multi-AZ)                                    │
│                                                                  │
│  Endpoint: jbilling-db.xxxxx.us-east-1.rds.amazonaws.com       │
└─────────────────────────────────────────────────────────────────┘
```

## Network Flow (AWS)

```
Internet
   │
   ▼
CloudFront (Static Assets)
   │
   ▼
ALB (Public Subnet)
   │
   ▼
API Gateway (Private Subnet)
   │
   ├─> Customer Service (Private Subnet)
   │   │
   │   └─> RDS (Private Subnet)
   │
   └─> Product Catalog (Private Subnet)
       │
       └─> RDS (Private Subnet)
```

## Security Groups

```
┌─────────────────────────────────────────────────────────────────┐
│ ALB Security Group                                               │
│ Inbound: 80, 443 from 0.0.0.0/0                                 │
│ Outbound: 8080 to API Gateway SG                                │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ API Gateway Security Group                                       │
│ Inbound: 8080 from ALB SG                                       │
│ Outbound: 8081, 8082 to Service SG                             │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ Service Security Group                                           │
│ Inbound: 8081, 8082 from API Gateway SG                        │
│ Outbound: 5432 to RDS SG                                        │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ RDS Security Group                                               │
│ Inbound: 5432 from Service SG                                   │
│ Outbound: None                                                  │
└─────────────────────────────────────────────────────────────────┘
```

## Deployment Architecture

```
GitHub Repository
   │
   ▼
GitHub Actions (CI/CD)
   │
   ├─> Build Docker Images
   │   ├─> api-gateway:latest
   │   ├─> customer-service:latest
   │   └─> product-catalog-service:latest
   │
   ├─> Push to ECR
   │   ├─> <account>.dkr.ecr.us-east-1.amazonaws.com/api-gateway
   │   ├─> <account>.dkr.ecr.us-east-1.amazonaws.com/customer-service
   │   └─> <account>.dkr.ecr.us-east-1.amazonaws.com/product-catalog-service
   │
   └─> Update ECS Services
       ├─> api-gateway (rolling update)
       ├─> customer-service (rolling update)
       └─> product-catalog-service (rolling update)
```

## Monitoring Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                      CloudWatch Logs                             │
│                                                                  │
│  Log Groups:                                                     │
│  - /ecs/api-gateway                                             │
│  - /ecs/customer-service                                        │
│  - /ecs/product-catalog-service                                 │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    CloudWatch Metrics                            │
│                                                                  │
│  Metrics:                                                        │
│  - ECS CPU/Memory Utilization                                   │
│  - ALB Request Count                                            │
│  - ALB Target Response Time                                     │
│  - RDS Connections                                              │
│  - Custom: Gateway Requests, Circuit Breaker State              │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    CloudWatch Alarms                             │
│                                                                  │
│  Alarms:                                                         │
│  - High CPU (> 80%)                                             │
│  - High Memory (> 80%)                                          │
│  - High Error Rate (> 5%)                                       │
│  - Circuit Breaker Open                                         │
│  - RDS Connection Limit                                         │
└─────────────────────────────────────────────────────────────────┘
```

## Scaling Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│              Application Auto Scaling                            │
│                                                                  │
│  Target Tracking Policies:                                      │
│  - CPU > 70% → Scale Out                                        │
│  - CPU < 30% → Scale In                                         │
│  - Memory > 70% → Scale Out                                     │
│                                                                  │
│  Min Capacity: 2 tasks per service                              │
│  Max Capacity: 10 tasks per service                             │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    ECS Service                                   │
│                                                                  │
│  Current: 2 tasks                                               │
│  Desired: 2-10 tasks (auto-scaled)                             │
│  Strategy: Rolling Update                                       │
│  Health Check: /actuator/health                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

**Architecture Version:** 1.0.0 (Phase 1 Complete)

**Last Updated:** [Current Date]

**Status:** ✅ Production Ready
