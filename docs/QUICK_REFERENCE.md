# Quick Reference Guide: Legacy vs Microservices

## Architecture Comparison at a Glance

| Aspect | Legacy jBilling | Modern Microservices |
|--------|----------------|---------------------|
| **Architecture Pattern** | Monolithic N-Tier | Event-Driven Microservices |
| **Deployment** | Single WAR/JAR | 9+ Independent Services |
| **Database** | Single Shared Database | Database per Service |
| **Scaling** | Vertical Only | Horizontal Auto-scaling |
| **Technology** | Grails/Groovy | Java 17, Node.js, Python |
| **Communication** | In-process calls | REST + Event Streaming |
| **Deployment Frequency** | Monthly | Multiple times per day |
| **Availability** | 99.5% | 99.9% target |
| **API Response Time** | 500ms (p95) | <200ms (p95) target |
| **MTTR** | 4 hours | <30 minutes target |
| **Cloud Native** | No | Yes |
| **Containerized** | No | Yes (Docker + Kubernetes) |
| **Service Mesh** | No | Yes (Istio) |
| **Event Streaming** | No | Yes (Kafka) |
| **Distributed Tracing** | No | Yes (Jaeger) |
| **Auto-scaling** | No | Yes (Kubernetes HPA) |
| **Circuit Breakers** | No | Yes (Resilience4j) |
| **API Gateway** | No | Yes (Kong) |

---

## Service Decomposition Map

### Legacy Monolith → Microservices

```
┌─────────────────────────────────────────────────────────┐
│                                                          │
│                  Legacy jBilling Monolith               │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.user             │────┼──→ Customer Service
│  │ - UserBL, ContactBL, CustomerSQL               │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.item             │────┼──→ Product Catalog Service
│  │ - ItemBL, PricingBL, ItemTypeBL                │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.order            │────┼──→ Order Service
│  │ - OrderBL, OrderLineBL, OrderStatusBL          │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.invoice          │────┼──→ Billing Service
│  │ - InvoiceBL, BillingProcessBL, TaxBL           │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.payment          │────┼──→ Payment Service
│  │ - PaymentBL, PaymentGatewayBL, RefundBL       │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.mediation        │────┼──→ Mediation Service
│  │ - MediationBL, RatingBL, MediationRecordBL     │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.notification     │────┼──→ Notification Service
│  │ - NotificationBL, EmailBL                      │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.report           │────┼──→ Reporting Service
│  │ - ReportBL, AgingBL, RevenueRecognitionBL      │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │ com.sapienter.jbilling.server.partner          │────┼──→ Partner Service
│  │ - PartnerBL, CommissionBL, PartnerPayoutBL     │    │
│  └────────────────────────────────────────────────┘    │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

---

## API Endpoint Mapping

### Customer Management

| Legacy API | Microservices API | Method |
|------------|-------------------|--------|
| `/jbilling/user/create` | `/api/v1/customers` | POST |
| `/jbilling/user/get/{id}` | `/api/v1/customers/{id}` | GET |
| `/jbilling/user/update/{id}` | `/api/v1/customers/{id}` | PUT |
| `/jbilling/user/delete/{id}` | `/api/v1/customers/{id}` | DELETE |
| `/jbilling/contact/list/{userId}` | `/api/v1/customers/{id}/contacts` | GET |

### Product Catalog

| Legacy API | Microservices API | Method |
|------------|-------------------|--------|
| `/jbilling/item/create` | `/api/v1/products` | POST |
| `/jbilling/item/get/{id}` | `/api/v1/products/{id}` | GET |
| `/jbilling/item/search` | `/api/v1/products/search` | GET |
| `/jbilling/pricing/calculate` | `/api/v1/pricing-plans/{id}/calculate` | POST |

### Order Management

| Legacy API | Microservices API | Method |
|------------|-------------------|--------|
| `/jbilling/order/create` | `/api/v1/orders` | POST |
| `/jbilling/order/get/{id}` | `/api/v1/orders/{id}` | GET |
| `/jbilling/order/update/{id}` | `/api/v1/orders/{id}` | PUT |
| `/jbilling/order/cancel/{id}` | `/api/v1/orders/{id}/cancel` | POST |

### Billing & Invoicing

| Legacy API | Microservices API | Method |
|------------|-------------------|--------|
| `/jbilling/invoice/generate` | `/api/v1/billing/generate-invoice` | POST |
| `/jbilling/invoice/get/{id}` | `/api/v1/invoices/{id}` | GET |
| `/jbilling/invoice/pdf/{id}` | `/api/v1/invoices/{id}/pdf` | GET |
| `/jbilling/invoice/send/{id}` | `/api/v1/invoices/{id}/send` | POST |

### Payment Processing

| Legacy API | Microservices API | Method |
|------------|-------------------|--------|
| `/jbilling/payment/process` | `/api/v1/payments/process` | POST |
| `/jbilling/payment/get/{id}` | `/api/v1/payments/{id}` | GET |
| `/jbilling/payment/refund/{id}` | `/api/v1/payments/{id}/refund` | POST |
| `/jbilling/paymentMethod/add` | `/api/v1/payment-methods` | POST |

---

## Database Schema Mapping

### Customer Data

| Legacy Table | Microservices Table | Service |
|--------------|---------------------|---------|
| `base_user` | `customers` | Customer Service |
| `contact` | `contacts` | Customer Service |
| `customer` | `customers` (merged) | Customer Service |

### Product Data

| Legacy Table | Microservices Table | Service |
|--------------|---------------------|---------|
| `item` | `products` | Product Catalog |
| `item_type` | `categories` | Product Catalog |
| `item_price` | `pricing_plans` | Product Catalog |

### Order Data

| Legacy Table | Microservices Table | Service |
|--------------|---------------------|---------|
| `purchase_order` | `orders` | Order Service |
| `order_line` | `order_lines` | Order Service |
| `order_status` | `order_statuses` | Order Service |

### Invoice Data

| Legacy Table | Microservices Table | Service |
|--------------|---------------------|---------|
| `invoice` | `invoices` | Billing Service |
| `invoice_line` | `invoice_lines` | Billing Service |

### Payment Data

| Legacy Table | Microservices Table | Service |
|--------------|---------------------|---------|
| `payment` | `payments` | Payment Service |
| `payment_method` | `payment_methods` | Payment Service |
| `payment_info_cc` | `payment_methods` (JSON) | Payment Service |

### Usage Data

| Legacy Table | Microservices Collection | Service |
|--------------|-------------------------|---------|
| `mediation_record` | `usage_records` (MongoDB) | Mediation Service |
| `mediation_record_line` | `usage_records` (embedded) | Mediation Service |

---

## Technology Stack Comparison

### Programming Languages

| Component | Legacy | Microservices |
|-----------|--------|---------------|
| Backend | Groovy/Grails | Java 17, Node.js, Python |
| Frontend | GSP (Groovy Server Pages) | React/Vue.js |
| Build Tool | Gradle | Maven/Gradle |

### Frameworks

| Component | Legacy | Microservices |
|-----------|--------|---------------|
| Web Framework | Grails | Spring Boot 3.x, Express, FastAPI |
| ORM | GORM (Grails) | Spring Data JPA, Mongoose |
| Security | Spring Security | Spring Security + OAuth 2.0 |
| Testing | Spock | JUnit 5, Mockito, Jest |

### Databases

| Type | Legacy | Microservices |
|------|--------|---------------|
| Relational | PostgreSQL (shared) | PostgreSQL (per service) |
| Document | None | MongoDB |
| Cache | None | Redis |
| Search | None | Elasticsearch |

### Infrastructure

| Component | Legacy | Microservices |
|-----------|--------|---------------|
| Application Server | Tomcat/JBoss | Embedded (Spring Boot) |
| Container | None | Docker |
| Orchestration | None | Kubernetes |
| Service Mesh | None | Istio |
| API Gateway | None | Kong |
| Message Broker | None | Apache Kafka |

### Observability

| Component | Legacy | Microservices |
|-----------|--------|---------------|
| Metrics | Basic logs | Prometheus + Grafana |
| Logging | Log files | ELK Stack (Elasticsearch, Logstash, Kibana) |
| Tracing | None | Jaeger |
| APM | None | Spring Boot Actuator + Micrometer |

---

## Communication Patterns

### Legacy (Monolith)

```
Controller → Service → DAO → Database
     ↓
In-process method calls
```

### Microservices

```
API Gateway → Service A ──REST──→ Service B
                ↓
            Kafka Event
                ↓
            Service C (async)
```

**Synchronous:**
- REST APIs (HTTP/JSON)
- gRPC (internal services)

**Asynchronous:**
- Kafka events
- Message queues

---

## Deployment Comparison

### Legacy Deployment

```
1. Build WAR file
2. Stop Tomcat server
3. Deploy WAR file
4. Start Tomcat server
5. Smoke test
6. Rollback if issues (manual)

Downtime: 5-10 minutes
Frequency: Monthly
Risk: High (all-or-nothing)
```

### Microservices Deployment

```
1. Build Docker image
2. Push to registry
3. Update Kubernetes deployment
4. Rolling update (zero downtime)
5. Health checks
6. Auto-rollback if issues

Downtime: Zero
Frequency: Multiple times per day
Risk: Low (isolated services)
```

---

## Scaling Comparison

### Legacy Scaling

```
┌─────────────────┐
│   Monolith      │  Add more RAM/CPU
│   (Vertical)    │  ↑ Expensive
└─────────────────┘  ↑ Limited
```

**Limitations:**
- Scale entire application
- Cannot scale individual modules
- Expensive hardware upgrades
- Downtime required

### Microservices Scaling

```
┌──────┐ ┌──────┐ ┌──────┐
│ Pod 1│ │ Pod 2│ │ Pod 3│  Add more pods
└──────┘ └──────┘ └──────┘  ↑ Cost-effective
                             ↑ Unlimited
```

**Benefits:**
- Scale individual services
- Auto-scaling based on load
- Cost-effective (pay for what you use)
- Zero downtime

---

## Resilience Patterns

### Legacy

- ❌ No circuit breakers
- ❌ No retry logic
- ❌ No bulkheads
- ❌ Single point of failure
- ❌ Cascading failures

### Microservices

- ✅ Circuit breakers (Resilience4j)
- ✅ Retry with exponential backoff
- ✅ Bulkhead pattern
- ✅ Fault isolation
- ✅ Graceful degradation

---

## Security Comparison

### Legacy

| Feature | Implementation |
|---------|----------------|
| Authentication | Session-based |
| Authorization | Role-based (RBAC) |
| API Security | Basic Auth / API Keys |
| Encryption | Database encryption |
| Secrets | Configuration files |

### Microservices

| Feature | Implementation |
|---------|----------------|
| Authentication | OAuth 2.0 / JWT |
| Authorization | RBAC + ABAC |
| API Security | JWT + API Gateway |
| Encryption | TLS + mTLS (service mesh) |
| Secrets | Vault / AWS Secrets Manager |
| Network Security | Network policies |
| PCI Compliance | Tokenization + encryption |

---

## Cost Comparison

### Legacy (Monthly)

| Item | Cost |
|------|------|
| VM Instance (8 vCPU, 32GB RAM) | $500 |
| Database (PostgreSQL) | $300 |
| Backup Storage | $50 |
| Monitoring | $50 |
| **Total** | **$900/month** |

### Microservices (Monthly)

| Item | Cost |
|------|------|
| Kubernetes Cluster | $2,000 |
| Databases (PostgreSQL, MongoDB, Redis) | $3,000 |
| Kafka Cluster | $1,500 |
| Monitoring & Logging | $500 |
| API Gateway | $500 |
| Service Mesh | $300 |
| **Total** | **$7,800/month** |

**Note:** Higher initial cost, but:
- Better scalability (scale down when not needed)
- Reduced operational costs
- Faster development velocity
- Better reliability (less downtime)

**ROI:** ~4.5 years based on operational savings and increased velocity

---

## Migration Timeline

```
Month 0: Pre-Migration
├── Assessment
├── Planning
└── Infrastructure Setup

Months 1-2: Foundation
├── Customer Service
└── Product Catalog Service

Months 3-4: Core Services
├── Order Service
├── Billing Service
└── Payment Service

Months 5-6: Supporting Services
├── Mediation Service
├── Notification Service
├── Reporting Service
└── Partner Service

Months 7-8: Optimization
├── Performance Tuning
├── Security Hardening
└── 100% Traffic Migration

Month 9: Decommission
├── Legacy Shutdown
└── Post-Migration Validation
```

---

## Key Takeaways

### Why Migrate?

1. **Scalability** - Scale individual services independently
2. **Resilience** - Fault isolation prevents cascading failures
3. **Velocity** - Deploy services independently, multiple times per day
4. **Technology Freedom** - Use best tool for each service
5. **Cloud Native** - Leverage cloud capabilities fully
6. **Team Autonomy** - Teams can work independently
7. **Cost Optimization** - Pay for what you use
8. **Future Proof** - Modern architecture for next decade

### Risks Mitigated

1. **Data Loss** - Dual-write pattern during migration
2. **Downtime** - Gradual traffic shift with rollback
3. **Performance** - Extensive testing before migration
4. **Integration** - API compatibility layer
5. **Complexity** - Phased approach with validation

### Success Factors

1. **Executive Support** - Management buy-in
2. **Skilled Team** - Microservices expertise
3. **Proper Planning** - Detailed roadmap
4. **Incremental Approach** - Strangler Fig pattern
5. **Monitoring** - Observability from day one
6. **Testing** - Comprehensive test strategy
7. **Communication** - Stakeholder updates

---

## Quick Commands

### Build All Services
```bash
./build-all.sh
```

### Run Locally
```bash
docker-compose up -d
./run-local.sh
```

### Deploy to Kubernetes
```bash
helm install jbilling ./helm-charts/jbilling
```

### View Logs
```bash
kubectl logs -f deployment/customer-service -n jbilling
```

### Scale Service
```bash
kubectl scale deployment customer-service --replicas=5 -n jbilling
```

### Check Health
```bash
curl http://localhost:8080/actuator/health
```

---

## Support & Resources

- **Documentation:** [Full Docs](./docs/)
- **Architecture:** [Microservices Architecture](./docs/MICROSERVICES_ARCHITECTURE.md)
- **Migration Plan:** [Migration Roadmap](./docs/MIGRATION_ROADMAP.md)
- **Parity Mapping:** [Feature Parity](./docs/PARITY_MAPPING.md)

---

**Last Updated:** [Current Date]
**Version:** 1.0.0
