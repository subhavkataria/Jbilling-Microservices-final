# jBilling Legacy Application - Architecture Analysis

## Executive Summary
jBilling is a monolithic billing and subscription management system built on Grails 2.4.4 framework with PostgreSQL database. This document analyzes the current architecture and proposes a modern microservices-based transformation.

---

## Current Architecture (Legacy Monolith)

### Technology Stack
- **Framework**: Grails 2.4.4 (Groovy/Java)
- **Java Version**: Java 8+
- **Database**: PostgreSQL 8+
- **ORM**: Hibernate 3.6.10
- **Web Services**: Apache CXF, Hessian
- **Messaging**: ActiveMQ
- **Caching**: Ehcache
- **Security**: Spring Security 3.x
- **Reporting**: JasperReports
- **Rules Engine**: Drools (DRL files)
- **Batch Processing**: Spring Batch
- **Build Tool**: Grails/Gradle

### Core Business Domains Identified

Based on the database schema and source code analysis, the system has **12 major business domains**:

#### 1. **User & Authentication Domain**
- Tables: `base_user`, `role`, `user_role_map`, `contact`, `contact_map`
- Manages user accounts, authentication, roles, and contact information
- Multi-tenancy support via `entity_id`

#### 2. **Customer Management Domain**
- Tables: `customer`, `customer_meta_field_map`, `account_type`
- Customer profiles, hierarchies (parent-child), balance management
- Sub-account support

#### 3. **Product Catalog Domain**
- Tables: `item`, `item_type`, `item_type_map`, `item_price`, `item_meta_field_map`
- Product/service definitions, pricing, categories
- Support for physical and digital products

#### 4. **Order Management Domain**
- Tables: `purchase_order`, `order_line`, `order_period`, `order_process`, `order_meta_field_map`
- Order lifecycle, recurring orders, one-time orders
- Order changes and amendments

#### 5. **Billing & Invoicing Domain**
- Tables: `invoice`, `invoice_line`, `billing_process`, `billing_process_configuration`
- Invoice generation, billing cycles
- Prorated billing, invoice delegation

#### 6. **Payment Processing Domain**
- Tables: `payment`, `payment_authorization`, `payment_invoice`, `payment_method`, `credit_card`, `ach`
- Payment processing, refunds, pre-authorization
- Multiple payment methods (CC, ACH, Cheque)

#### 7. **Mediation Domain** (Telecom-specific)
- Tables: `mediation_cfg`, `mediation_process`, `mediation_record`
- CDR (Call Detail Record) processing
- Rating and pricing of usage events

#### 8. **Partner/Reseller Domain**
- Tables: `partner`, `partner_payout`, `partner_range`, `partner_meta_field_map`
- Partner commission management
- Referral fee calculations

#### 9. **Notification Domain**
- Tables: `notification_message`, `notification_message_type`, `notification_message_arch`
- Email, SMS notifications
- Multi-language support

#### 10. **Reporting Domain**
- Tables: `report`, `report_type`, `report_parameter`
- JasperReports integration
- Invoice templates, financial reports

#### 11. **Discount & Promotion Domain**
- Tables: `promotion`, `promotion_user_map`, `discount`
- Promotional codes, discounts
- Time-bound offers

#### 12. **Configuration & Metadata Domain**
- Tables: `entity`, `meta_field_name`, `meta_field_value`, `preference`, `pluggable_task`
- Multi-tenant configuration
- Custom fields (meta-fields)
- Plugin architecture

### Key Architectural Patterns (Current)

1. **Monolithic Layered Architecture**
   - Presentation Layer: Grails Controllers + GSP Views
   - Service Layer: Session Beans (EJB-style)
   - Business Logic Layer: BL (Business Logic) classes
   - Data Access Layer: DAS (Data Access Service) + Hibernate

2. **Plugin Architecture**
   - Pluggable tasks for extensibility
   - Payment gateways, notification handlers, pricing rules

3. **Event-Driven Components**
   - Internal events system
   - Spring event publishing
   - ActiveMQ for async processing

4. **Rules Engine Integration**
   - Drools for pricing rules
   - Validation rules
   - Provisioning rules

### Current Pain Points

1. **Scalability Issues**
   - Cannot scale individual components independently
   - Database becomes bottleneck
   - Billing process locks entire system

2. **Deployment Complexity**
   - Single deployment unit
   - Downtime required for updates
   - Risk of cascading failures

3. **Technology Debt**
   - Grails 2.4.4 (EOL)
   - Java 8 (outdated)
   - Hibernate 3.x (legacy)
   - Spring Security 3.x (unsupported)

4. **Development Challenges**
   - Large codebase difficult to navigate
   - Long build times
   - Tight coupling between modules
   - Testing complexity

5. **Operational Issues**
   - Single point of failure
   - Resource contention
   - Difficult to monitor individual components

---

## Proposed Modern Microservices Architecture

### Design Principles

1. **Domain-Driven Design (DDD)**: Each microservice represents a bounded context
2. **API-First**: RESTful APIs with OpenAPI/Swagger documentation
3. **Database per Service**: Each service owns its data
4. **Event-Driven**: Asynchronous communication via message broker
5. **Cloud-Native**: Containerized, orchestrated, observable

### Microservices Breakdown

#### Core Services (12 Microservices)

```
┌─────────────────────────────────────────────────────────────┐
│                     API Gateway Layer                        │
│              (Kong / Spring Cloud Gateway)                   │
└─────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
┌───────▼────────┐   ┌───────▼────────┐   ┌───────▼────────┐
│  Identity &    │   │   Customer     │   │    Product     │
│  Auth Service  │   │   Service      │   │    Catalog     │
│                │   │                │   │    Service     │
│  - Users       │   │  - Customers   │   │  - Items       │
│  - Roles       │   │  - Accounts    │   │  - Pricing     │
│  - Contacts    │   │  - Hierarchy   │   │  - Categories  │
└────────────────┘   └────────────────┘   └────────────────┘

┌────────────────┐   ┌────────────────┐   ┌────────────────┐
│  Order         │   │   Billing      │   │   Payment      │
│  Management    │   │   Service      │   │   Service      │
│                │   │                │   │                │
│  - Orders      │   │  - Invoices    │   │  - Payments    │
│  - Order Lines │   │  - Billing Run │   │  - Refunds     │
│  - Subscriptions│  │  - Prorating   │   │  - Gateway Intg│
└────────────────┘   └────────────────┘   └────────────────┘

┌────────────────┐   ┌────────────────┐   ┌────────────────┐
│  Mediation     │   │   Partner      │   │  Notification  │
│  Service       │   │   Service      │   │  Service       │
│                │   │                │   │                │
│  - CDR Process │   │  - Partners    │   │  - Email       │
│  - Rating      │   │  - Commissions │   │  - SMS         │
│  - Usage       │   │  - Payouts     │   │  - Templates   │
└────────────────┘   └────────────────┘   └────────────────┘

┌────────────────┐   ┌────────────────┐   ┌────────────────┐
│  Reporting     │   │   Discount     │   │  Configuration │
│  Service       │   │   Service      │   │  Service       │
│                │   │                │   │                │
│  - Reports     │   │  - Promotions  │   │  - Entities    │
│  - Analytics   │   │  - Coupons     │   │  - Meta-fields │
│  - Exports     │   │  - Campaigns   │   │  - Preferences │
└────────────────┘   └────────────────┘   └────────────────┘
```

#### Supporting Services

```
┌────────────────┐   ┌────────────────┐   ┌────────────────┐
│  Service       │   │   Config       │   │   Monitoring   │
│  Discovery     │   │   Server       │   │   & Logging    │
│  (Consul/      │   │   (Spring      │   │   (ELK Stack/  │
│   Eureka)      │   │    Cloud)      │   │    Prometheus) │
└────────────────┘   └────────────────┘   └────────────────┘
```

### Technology Stack (Modern)

#### Backend Services
- **Language**: Java 17+ / Kotlin
- **Framework**: Spring Boot 3.x
- **API**: REST (Spring Web) + GraphQL (optional)
- **Database**: PostgreSQL 15+ (per service)
- **ORM**: Spring Data JPA / jOOQ
- **Caching**: Redis
- **Message Broker**: Apache Kafka / RabbitMQ
- **Service Mesh**: Istio / Linkerd
- **Container**: Docker
- **Orchestration**: Kubernetes

#### Frontend (Decoupled)
- **Framework**: React / Vue.js / Angular
- **State Management**: Redux / Vuex
- **API Client**: Axios / Fetch API

#### DevOps & Infrastructure
- **CI/CD**: Jenkins / GitLab CI / GitHub Actions
- **IaC**: Terraform / Pulumi
- **Monitoring**: Prometheus + Grafana
- **Logging**: ELK Stack (Elasticsearch, Logstash, Kibana)
- **Tracing**: Jaeger / Zipkin
- **API Gateway**: Kong / Spring Cloud Gateway
- **Service Discovery**: Consul / Eureka

### Data Management Strategy

#### Database per Service Pattern

Each microservice has its own database schema:

```
┌─────────────────────────────────────────────────────────┐
│  Identity Service DB    │  Customer Service DB          │
│  - users                │  - customers                  │
│  - roles                │  - customer_accounts          │
│  - contacts             │  - customer_hierarchy         │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│  Order Service DB       │  Billing Service DB           │
│  - orders               │  - invoices                   │
│  - order_lines          │  - invoice_lines              │
│  - subscriptions        │  - billing_runs               │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│  Payment Service DB     │  Product Catalog DB           │
│  - payments             │  - products                   │
│  - payment_methods      │  - prices                     │
│  - transactions         │  - categories                 │
└─────────────────────────────────────────────────────────┘
```

#### Data Consistency Patterns

1. **Saga Pattern**: For distributed transactions
   - Order → Billing → Payment flow
   - Choreography-based (event-driven)
   - Compensation logic for rollbacks

2. **Event Sourcing**: For audit trails
   - Payment events
   - Order state changes
   - Billing process events

3. **CQRS**: For read-heavy operations
   - Reporting service
   - Customer dashboard
   - Analytics

### Communication Patterns

#### Synchronous Communication
- **REST APIs**: For request-response operations
- **gRPC**: For internal service-to-service (high performance)

#### Asynchronous Communication
- **Event Bus (Kafka)**: Domain events
  - `OrderCreated`, `InvoiceGenerated`, `PaymentProcessed`
  - `CustomerUpdated`, `ProductPriceChanged`

#### Event Flow Example

```
Order Service → [OrderCreated Event] → Kafka
                                         ↓
                    ┌────────────────────┼────────────────────┐
                    ↓                    ↓                    ↓
            Billing Service      Notification Service   Analytics Service
            (Generate Invoice)   (Send Confirmation)    (Update Metrics)
```

### Security Architecture

#### Authentication & Authorization
- **OAuth 2.0 / OpenID Connect**: Token-based auth
- **JWT**: Stateless authentication
- **API Gateway**: Centralized auth enforcement
- **Service-to-Service**: mTLS (mutual TLS)

#### Security Layers
```
┌─────────────────────────────────────────────────────────┐
│  API Gateway (Kong)                                      │
│  - Rate Limiting                                         │
│  - OAuth 2.0 / JWT Validation                           │
│  - IP Whitelisting                                       │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│  Service Mesh (Istio)                                    │
│  - mTLS between services                                 │
│  - Authorization policies                                │
│  - Traffic encryption                                    │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│  Microservices                                           │
│  - Method-level security (@PreAuthorize)                │
│  - Data encryption at rest                               │
│  - Audit logging                                         │
└─────────────────────────────────────────────────────────┘
```

### Observability

#### Three Pillars

1. **Metrics** (Prometheus + Grafana)
   - Service health, latency, throughput
   - Business metrics (orders/sec, revenue)
   - Resource utilization

2. **Logging** (ELK Stack)
   - Centralized log aggregation
   - Structured logging (JSON)
   - Correlation IDs for tracing

3. **Distributed Tracing** (Jaeger)
   - Request flow across services
   - Performance bottleneck identification
   - Dependency mapping

---

## Migration Strategy

### Phase 1: Preparation (2-3 months)
1. **Code Analysis**
   - Identify dependencies between modules
   - Map database relationships
   - Document APIs

2. **Infrastructure Setup**
   - Kubernetes cluster
   - CI/CD pipelines
   - Monitoring stack

3. **Team Training**
   - Microservices patterns
   - Spring Boot 3.x
   - Kubernetes basics

### Phase 2: Strangler Fig Pattern (6-12 months)

Gradually extract services from monolith:

```
Priority Order:
1. Notification Service (least dependencies)
2. Reporting Service (read-only)
3. Product Catalog Service
4. Payment Service (critical but isolated)
5. Customer Service
6. Order Service
7. Billing Service (most complex)
8. Mediation Service
9. Partner Service
10. Discount Service
11. Configuration Service
12. Identity Service (last - most dependencies)
```

### Phase 3: Data Migration (Parallel to Phase 2)
1. **Dual Write**: Write to both old and new databases
2. **Data Sync**: Background jobs to sync historical data
3. **Validation**: Compare data consistency
4. **Cutover**: Switch reads to new database

### Phase 4: Decommission Monolith (2-3 months)
1. Route all traffic through new services
2. Monitor for issues
3. Shut down monolith
4. Archive legacy code

---

## API Design Examples

### RESTful API Standards

#### Order Service API

```yaml
# OpenAPI 3.0 Specification
paths:
  /api/v1/orders:
    post:
      summary: Create new order
      requestBody:
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateOrderRequest'
      responses:
        '201':
          description: Order created
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/OrderResponse'
    get:
      summary: List orders
      parameters:
        - name: customerId
          in: query
          schema:
            type: integer
        - name: status
          in: query
          schema:
            type: string
            enum: [ACTIVE, SUSPENDED, CANCELLED]
      responses:
        '200':
          description: List of orders

  /api/v1/orders/{orderId}:
    get:
      summary: Get order details
    put:
      summary: Update order
    delete:
      summary: Cancel order
```

#### Payment Service API

```yaml
paths:
  /api/v1/payments:
    post:
      summary: Process payment
      requestBody:
        content:
          application/json:
            schema:
              type: object
              properties:
                amount:
                  type: number
                currency:
                  type: string
                customerId:
                  type: integer
                paymentMethodId:
                  type: integer
                invoiceId:
                  type: integer
      responses:
        '200':
          description: Payment processed
        '402':
          description: Payment failed
```

### Event Schemas

#### Domain Events (Kafka)

```json
// OrderCreatedEvent
{
  "eventId": "uuid",
  "eventType": "OrderCreated",
  "timestamp": "2024-01-15T10:30:00Z",
  "aggregateId": "order-12345",
  "version": 1,
  "payload": {
    "orderId": 12345,
    "customerId": 67890,
    "orderLines": [...],
    "totalAmount": 150.00,
    "currency": "USD"
  }
}

// InvoiceGeneratedEvent
{
  "eventId": "uuid",
  "eventType": "InvoiceGenerated",
  "timestamp": "2024-01-15T10:35:00Z",
  "aggregateId": "invoice-54321",
  "version": 1,
  "payload": {
    "invoiceId": 54321,
    "orderId": 12345,
    "customerId": 67890,
    "amount": 150.00,
    "dueDate": "2024-02-15"
  }
}
```

---

## Deployment Architecture

### Kubernetes Deployment

```yaml
# Example: Order Service Deployment
apiVersion: apps/v1
kind: Deployment
metadata:
  name: order-service
  namespace: billing
spec:
  replicas: 3
  selector:
    matchLabels:
      app: order-service
  template:
    metadata:
      labels:
        app: order-service
        version: v1
    spec:
      containers:
      - name: order-service
        image: billing/order-service:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "production"
        - name: DATABASE_URL
          valueFrom:
            secretKeyRef:
              name: order-db-secret
              key: url
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8080
          initialDelaySeconds: 30
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 20
---
apiVersion: v1
kind: Service
metadata:
  name: order-service
  namespace: billing
spec:
  selector:
    app: order-service
  ports:
  - port: 80
    targetPort: 8080
  type: ClusterIP
```

---

## Benefits of Modern Architecture

### Technical Benefits
1. **Independent Scalability**: Scale payment service separately during peak times
2. **Technology Flexibility**: Use different tech stacks per service
3. **Fault Isolation**: Failure in reporting doesn't affect billing
4. **Faster Deployments**: Deploy order service without touching payment
5. **Better Performance**: Optimized databases per service

### Business Benefits
1. **Faster Time-to-Market**: Parallel development teams
2. **Reduced Risk**: Smaller, isolated changes
3. **Cost Optimization**: Scale only what's needed
4. **Better Reliability**: 99.9%+ uptime achievable
5. **Innovation**: Easier to experiment with new features

### Operational Benefits
1. **Clear Ownership**: Teams own specific services
2. **Better Monitoring**: Service-level metrics
3. **Easier Troubleshooting**: Isolated logs and traces
4. **Automated Operations**: GitOps, auto-scaling
5. **Disaster Recovery**: Service-level backups

---

## Risks & Mitigation

| Risk | Impact | Mitigation |
|------|--------|------------|
| Data consistency issues | High | Implement Saga pattern, event sourcing |
| Network latency | Medium | Use caching, async communication |
| Operational complexity | High | Invest in observability, automation |
| Team learning curve | Medium | Training, pair programming, documentation |
| Migration failures | High | Strangler pattern, feature flags, rollback plans |

---

## Success Metrics

### Technical KPIs
- Service uptime: 99.9%
- API response time: p95 < 200ms
- Deployment frequency: Multiple times per day
- Mean time to recovery (MTTR): < 1 hour

### Business KPIs
- Feature delivery time: 50% reduction
- System availability: 99.9%
- Cost per transaction: 30% reduction
- Customer satisfaction: Improved NPS

---

## Conclusion

The transformation from jBilling monolith to modern microservices architecture is a significant undertaking but offers substantial benefits in scalability, maintainability, and business agility. The proposed 12-service architecture maintains feature parity while enabling independent development, deployment, and scaling of each business domain.

**Recommended Approach**: Strangler Fig Pattern over 12-18 months with continuous delivery of value.
