# jBilling Architecture Diagrams

## 1. Current Monolithic Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Web Browser / API Client                 │
└────────────────────────────┬────────────────────────────────┘
                             │ HTTP/HTTPS
                             ▼
┌─────────────────────────────────────────────────────────────┐
│                    Grails Application Server                 │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Presentation Layer (GSP Views)           │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │         Controllers (Grails Controllers)              │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │    Service Layer (Session Beans - EJB Style)         │  │
│  │  ┌────────┬────────┬────────┬────────┬────────┐     │  │
│  │  │Customer│ Order  │Billing │Payment │Invoice │     │  │
│  │  │Service │Service │Service │Service │Service │     │  │
│  │  └────────┴────────┴────────┴────────┴────────┘     │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │      Business Logic Layer (BL Classes)                │  │
│  │  ┌────────┬────────┬────────┬────────┬────────┐     │  │
│  │  │Customer│OrderBL │Billing │Payment │Invoice │     │  │
│  │  │   BL   │        │  BL    │  BL    │  BL    │     │  │
│  │  └────────┴────────┴────────┴────────┴────────┘     │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │    Data Access Layer (DAS + Hibernate)                │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │         Pluggable Tasks (Payment Gateways, etc)       │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Rules Engine (Drools)                     │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────┘
                             │ JDBC
                             ▼
┌─────────────────────────────────────────────────────────────┐
│              PostgreSQL Database (Single Instance)           │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  All Tables: users, customers, orders, invoices,     │  │
│  │  payments, products, partners, etc. (100+ tables)    │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘

Problems:
❌ Single point of failure
❌ Cannot scale components independently
❌ Tight coupling
❌ Long deployment cycles
❌ Technology lock-in
```

## 2. Target Microservices Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                  Client Applications                         │
│         Web UI (React) | Mobile App | External APIs         │
└────────────────────────────┬────────────────────────────────┘
                             │ HTTPS
                             ▼
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway (Kong)                        │
│  • Authentication (OAuth 2.0 / JWT)                         │
│  • Rate Limiting                                             │
│  • Request Routing                                           │
│  • Load Balancing                                            │
└────────────────────────────┬────────────────────────────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│  Identity    │    │  Customer    │    │   Product    │
│  Service     │    │  Service     │    │   Catalog    │
│              │    │              │    │   Service    │
│ Spring Boot  │    │ Spring Boot  │    │ Spring Boot  │
│ PostgreSQL   │    │ PostgreSQL   │    │ PostgreSQL   │
└──────┬───────┘    └──────┬───────┘    └──────┬───────┘
       │                   │                    │
       └───────────────────┼────────────────────┘
                           │
                           ▼
              ┌────────────────────────┐
              │   Message Broker       │
              │   (Apache Kafka)       │
              │                        │
              │  Topics:               │
              │  - order-events        │
              │  - payment-events      │
              │  - invoice-events      │
              │  - customer-events     │
              └────────────────────────┘
                           │
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   Order      │    │   Billing    │    │   Payment    │
│   Service    │    │   Service    │    │   Service    │
│              │    │              │    │              │
│ Spring Boot  │    │ Spring Boot  │    │ Spring Boot  │
│ PostgreSQL   │    │ PostgreSQL   │    │ PostgreSQL   │
└──────────────┘    └──────────────┘    └──────────────┘

┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│  Mediation   │    │   Partner    │    │ Notification │
│  Service     │    │   Service    │    │   Service    │
│              │    │              │    │              │
│ Spring Boot  │    │ Spring Boot  │    │ Spring Boot  │
│ PostgreSQL   │    │ PostgreSQL   │    │ Redis Cache  │
└──────────────┘    └──────────────┘    └──────────────┘

┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│  Reporting   │    │   Discount   │    │Configuration │
│  Service     │    │   Service    │    │   Service    │
│              │    │              │    │              │
│ Spring Boot  │    │ Spring Boot  │    │ Spring Boot  │
│ Read Replica │    │ PostgreSQL   │    │ PostgreSQL   │
└──────────────┘    └──────────────┘    └──────────────┘

Benefits:
✓ Independent scaling
✓ Fault isolation
✓ Technology flexibility
✓ Faster deployments
✓ Better observability
```

## 3. Service Mesh Architecture (Istio)

```
┌─────────────────────────────────────────────────────────────┐
│                    Kubernetes Cluster                        │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │              Istio Control Plane                    │    │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐        │    │
│  │  │  Pilot   │  │  Citadel │  │  Galley  │        │    │
│  │  │(Traffic) │  │(Security)│  │(Config)  │        │    │
│  │  └──────────┘  └──────────┘  └──────────┘        │    │
│  └────────────────────────────────────────────────────┘    │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │              Data Plane (Envoy Proxies)             │    │
│  │                                                      │    │
│  │  ┌─────────────────────────────────────────────┐  │    │
│  │  │  Order Service Pod                          │  │    │
│  │  │  ┌──────────────┐  ┌──────────────┐       │  │    │
│  │  │  │    Envoy     │  │    Order     │       │  │    │
│  │  │  │    Proxy     │→ │   Service    │       │  │    │
│  │  │  │  (Sidecar)   │  │  Container   │       │  │    │
│  │  │  └──────────────┘  └──────────────┘       │  │    │
│  │  └─────────────────────────────────────────────┘  │    │
│  │                                                      │    │
│  │  ┌─────────────────────────────────────────────┐  │    │
│  │  │  Payment Service Pod                        │  │    │
│  │  │  ┌──────────────┐  ┌──────────────┐       │  │    │
│  │  │  │    Envoy     │  │   Payment    │       │  │    │
│  │  │  │    Proxy     │→ │   Service    │       │  │    │
│  │  │  │  (Sidecar)   │  │  Container   │       │  │    │
│  │  │  └──────────────┘  └──────────────┘       │  │    │
│  │  └─────────────────────────────────────────────┘  │    │
│  │                                                      │    │
│  │  Features:                                           │    │
│  │  • mTLS between services                            │    │
│  │  • Traffic management (A/B, Canary)                │    │
│  │  • Circuit breaking                                  │    │
│  │  • Retry logic                                       │    │
│  │  • Observability (metrics, traces)                  │    │
│  └────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
```

## 4. Event-Driven Communication Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    Order Creation Flow                       │
└─────────────────────────────────────────────────────────────┘

Step 1: Create Order
┌──────────────┐
│   Client     │
└──────┬───────┘
       │ POST /api/v1/orders
       ▼
┌──────────────┐
│ API Gateway  │
└──────┬───────┘
       │
       ▼
┌──────────────┐
│    Order     │  1. Validate customer
│   Service    │  2. Validate products
│              │  3. Create order
└──────┬───────┘  4. Publish event
       │
       │ Publish: OrderCreatedEvent
       ▼
┌─────────────────────────────────────────────────────────────┐
│                    Kafka Topic: order-events                 │
└─────────────────────────────────────────────────────────────┘
       │
       ├──────────────────┬──────────────────┬─────────────────┐
       ▼                  ▼                  ▼                 ▼
┌──────────────┐   ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│   Billing    │   │ Notification │  │   Customer   │  │  Analytics   │
│   Service    │   │   Service    │  │   Service    │  │   Service    │
│              │   │              │  │              │  │              │
│ Generate     │   │ Send order   │  │ Update       │  │ Track        │
│ invoice      │   │ confirmation │  │ balance      │  │ metrics      │
└──────┬───────┘   └──────────────┘  └──────────────┘  └──────────────┘
       │
       │ Publish: InvoiceGeneratedEvent
       ▼
┌─────────────────────────────────────────────────────────────┐
│                  Kafka Topic: invoice-events                 │
└─────────────────────────────────────────────────────────────┘
       │
       ├──────────────────┬──────────────────┐
       ▼                  ▼                  ▼
┌──────────────┐   ┌──────────────┐  ┌──────────────┐
│   Payment    │   │ Notification │  │   Customer   │
│   Service    │   │   Service    │  │   Service    │
│              │   │              │  │              │
│ Process      │   │ Send invoice │  │ Update       │
│ payment      │   │ email        │  │ balance      │
└──────────────┘   └──────────────┘  └──────────────┘
```

## 5. Saga Pattern - Distributed Transaction

```
┌─────────────────────────────────────────────────────────────┐
│              Order Creation Saga (Choreography)              │
└─────────────────────────────────────────────────────────────┘

Success Flow:
─────────────

1. Order Service
   ┌──────────────┐
   │ Create Order │ → Publish: OrderCreated
   └──────────────┘
          │
          ▼
2. Inventory Service
   ┌──────────────┐
   │Reserve Items │ → Publish: InventoryReserved
   └──────────────┘
          │
          ▼
3. Payment Service
   ┌──────────────┐
   │Process Pay   │ → Publish: PaymentProcessed
   └──────────────┘
          │
          ▼
4. Order Service
   ┌──────────────┐
   │Confirm Order │ → Publish: OrderConfirmed
   └──────────────┘

Failure Flow (Compensation):
────────────────────────────

1. Order Service
   ┌──────────────┐
   │ Create Order │ → Publish: OrderCreated
   └──────────────┘
          │
          ▼
2. Inventory Service
   ┌──────────────┐
   │Reserve Items │ → Publish: InventoryReserved
   └──────────────┘
          │
          ▼
3. Payment Service
   ┌──────────────┐
   │Process Pay   │ → Publish: PaymentFailed ❌
   └──────────────┘
          │
          ▼
4. Inventory Service (Compensate)
   ┌──────────────┐
   │Release Items │ → Publish: InventoryReleased
   └──────────────┘
          │
          ▼
5. Order Service (Compensate)
   ┌──────────────┐
   │Cancel Order  │ → Publish: OrderCancelled
   └──────────────┘
```

## 6. Database per Service Pattern

```
┌─────────────────────────────────────────────────────────────┐
│                  Microservices Data Isolation                │
└─────────────────────────────────────────────────────────────┘

┌──────────────┐         ┌──────────────┐         ┌──────────────┐
│    Order     │         │   Customer   │         │   Product    │
│   Service    │         │   Service    │         │   Catalog    │
└──────┬───────┘         └──────┬───────┘         └──────┬───────┘
       │                        │                        │
       │ Private                │ Private                │ Private
       │ Access                 │ Access                 │ Access
       ▼                        ▼                        ▼
┌──────────────┐         ┌──────────────┐         ┌──────────────┐
│   Order DB   │         │ Customer DB  │         │  Product DB  │
│              │         │              │         │              │
│ • orders     │         │ • customers  │         │ • products   │
│ • order_lines│         │ • accounts   │         │ • prices     │
│ • subscript. │         │ • balances   │         │ • categories │
└──────────────┘         └──────────────┘         └──────────────┘

Data Sharing via:
• API calls (synchronous)
• Events (asynchronous)
• CQRS read models (eventual consistency)

Benefits:
✓ Independent scaling
✓ Technology choice per service
✓ Schema evolution independence
✓ Fault isolation
```

## 7. Observability Stack

```
┌─────────────────────────────────────────────────────────────┐
│                    Three Pillars of Observability            │
└─────────────────────────────────────────────────────────────┘

1. METRICS (Prometheus + Grafana)
   ─────────────────────────────────
   
   Microservices → Prometheus → Grafana Dashboards
   
   Metrics:
   • Request rate (req/sec)
   • Error rate (%)
   • Latency (p50, p95, p99)
   • CPU/Memory usage
   • Database connections
   • Kafka lag

2. LOGS (ELK Stack)
   ─────────────────
   
   Microservices → Filebeat → Logstash → Elasticsearch → Kibana
   
   Log Format (JSON):
   {
     "timestamp": "2024-01-15T10:30:00Z",
     "service": "order-service",
     "level": "INFO",
     "traceId": "abc123",
     "spanId": "def456",
     "message": "Order created",
     "orderId": 12345
   }

3. TRACES (Jaeger)
   ────────────────
   
   Request Flow Visualization:
   
   API Gateway (50ms)
      │
      ├─→ Order Service (100ms)
      │     │
      │     ├─→ Customer Service (30ms)
      │     │
      │     └─→ Product Service (40ms)
      │
      └─→ Billing Service (80ms)
            │
            └─→ Payment Service (120ms)
   
   Total: 420ms

┌─────────────────────────────────────────────────────────────┐
│                    Unified Dashboard                         │
│                                                              │
│  Service Health  │  Request Rate  │  Error Rate  │  Latency │
│  ──────────────  │  ────────────  │  ──────────  │  ─────── │
│  Order:    ✓     │  1,234 req/s   │  0.5%        │  120ms   │
│  Payment:  ✓     │    456 req/s   │  1.2%        │  250ms   │
│  Billing:  ⚠     │    789 req/s   │  3.5%        │  450ms   │
│                                                              │
│  Recent Alerts:                                              │
│  • Payment Service: High latency (p95 > 500ms)              │
│  • Billing Service: Error rate above threshold              │
└─────────────────────────────────────────────────────────────┘
```

## 8. Deployment Pipeline (CI/CD)

```
┌─────────────────────────────────────────────────────────────┐
│                    GitOps Workflow                           │
└─────────────────────────────────────────────────────────────┘

Developer
    │
    │ git push
    ▼
┌──────────────┐
│  Git Repo    │
│  (GitHub)    │
└──────┬───────┘
       │ Webhook
       ▼
┌──────────────┐
│   Jenkins    │
│   Pipeline   │
└──────┬───────┘
       │
       ├─→ 1. Build (Maven/Gradle)
       │
       ├─→ 2. Unit Tests
       │
       ├─→ 3. Code Quality (SonarQube)
       │
       ├─→ 4. Security Scan (Snyk)
       │
       ├─→ 5. Build Docker Image
       │
       ├─→ 6. Push to Registry (ECR)
       │
       ├─→ 7. Integration Tests
       │
       └─→ 8. Deploy to Dev
              │
              ├─→ 9. Smoke Tests
              │
              ├─→ 10. Deploy to Staging
              │
              ├─→ 11. E2E Tests
              │
              └─→ 12. Deploy to Production (Canary)
                     │
                     ├─→ 5% traffic
                     ├─→ Monitor (15 min)
                     ├─→ 25% traffic
                     ├─→ Monitor (15 min)
                     ├─→ 50% traffic
                     ├─→ Monitor (15 min)
                     └─→ 100% traffic

Rollback Trigger:
• Error rate > 5%
• Latency p95 > 2x baseline
• Manual intervention
```

This comprehensive set of diagrams provides visual representation of the entire modernization architecture.
