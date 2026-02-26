# Microservices Detailed Specifications

## Service 1: Identity & Authentication Service

### Responsibility
Manages user authentication, authorization, roles, and contact information.

### Database Schema
```sql
-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(200),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    last_login TIMESTAMP,
    failed_attempts INT DEFAULT 0,
    locked_until TIMESTAMP,
    version INT NOT NULL DEFAULT 0
);

-- Roles table
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    UNIQUE(entity_id, name)
);

-- User-Role mapping
CREATE TABLE user_roles (
    user_id BIGINT REFERENCES users(id),
    role_id BIGINT REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);

-- Contacts table
CREATE TABLE contacts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    organization_name VARCHAR(200),
    email VARCHAR(200),
    phone VARCHAR(20),
    address_line1 VARCHAR(100),
    address_line2 VARCHAR(100),
    city VARCHAR(50),
    state VARCHAR(30),
    postal_code VARCHAR(15),
    country_code VARCHAR(2),
    contact_type VARCHAR(20),
    is_primary BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL
);
```

### API Endpoints

```yaml
# Authentication
POST   /api/v1/auth/login
POST   /api/v1/auth/logout
POST   /api/v1/auth/refresh
POST   /api/v1/auth/forgot-password
POST   /api/v1/auth/reset-password

# Users
GET    /api/v1/users
POST   /api/v1/users
GET    /api/v1/users/{userId}
PUT    /api/v1/users/{userId}
DELETE /api/v1/users/{userId}
GET    /api/v1/users/{userId}/roles
POST   /api/v1/users/{userId}/roles
DELETE /api/v1/users/{userId}/roles/{roleId}

# Contacts
GET    /api/v1/users/{userId}/contacts
POST   /api/v1/users/{userId}/contacts
GET    /api/v1/contacts/{contactId}
PUT    /api/v1/contacts/{contactId}
DELETE /api/v1/contacts/{contactId}

# Roles
GET    /api/v1/roles
POST   /api/v1/roles
GET    /api/v1/roles/{roleId}
PUT    /api/v1/roles/{roleId}
DELETE /api/v1/roles/{roleId}
```

### Events Published
- `UserCreated`
- `UserUpdated`
- `UserDeleted`
- `UserLoggedIn`
- `UserPasswordChanged`
- `ContactCreated`
- `ContactUpdated`

### Technology Stack
- Spring Boot 3.2
- Spring Security 6
- JWT for tokens
- PostgreSQL 15
- Redis for session cache

---

## Service 2: Customer Service

### Responsibility
Manages customer profiles, account hierarchies, balances, and customer-specific metadata.

### Database Schema
```sql
-- Customers table
CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    entity_id BIGINT NOT NULL,
    parent_customer_id BIGINT REFERENCES customers(id),
    is_parent BOOLEAN DEFAULT false,
    account_type_id BIGINT NOT NULL,
    balance_type VARCHAR(20) NOT NULL,
    dynamic_balance DECIMAL(22,10),
    credit_limit DECIMAL(22,10),
    auto_recharge_amount DECIMAL(22,10),
    invoice_delivery_method VARCHAR(20),
    due_date_unit VARCHAR(10),
    due_date_value INT,
    exclude_aging BOOLEAN DEFAULT false,
    use_parent_pricing BOOLEAN DEFAULT false,
    notes TEXT,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version INT NOT NULL DEFAULT 0
);

-- Account Types
CREATE TABLE account_types (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    billing_cycle VARCHAR(20),
    invoice_design VARCHAR(50),
    created_at TIMESTAMP NOT NULL
);

-- Customer Meta Fields
CREATE TABLE customer_meta_fields (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT REFERENCES customers(id),
    field_name VARCHAR(100) NOT NULL,
    field_value TEXT,
    data_type VARCHAR(20) NOT NULL
);

-- Customer Notes
CREATE TABLE customer_notes (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT REFERENCES customers(id),
    note_text TEXT NOT NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

### API Endpoints

```yaml
# Customers
GET    /api/v1/customers
POST   /api/v1/customers
GET    /api/v1/customers/{customerId}
PUT    /api/v1/customers/{customerId}
DELETE /api/v1/customers/{customerId}
GET    /api/v1/customers/{customerId}/balance
PUT    /api/v1/customers/{customerId}/balance
GET    /api/v1/customers/{customerId}/children
GET    /api/v1/customers/{customerId}/hierarchy

# Account Types
GET    /api/v1/account-types
POST   /api/v1/account-types
GET    /api/v1/account-types/{typeId}
PUT    /api/v1/account-types/{typeId}

# Customer Notes
GET    /api/v1/customers/{customerId}/notes
POST   /api/v1/customers/{customerId}/notes
```

### Events Published
- `CustomerCreated`
- `CustomerUpdated`
- `CustomerDeleted`
- `CustomerBalanceChanged`
- `CustomerStatusChanged`

### Events Consumed
- `UserCreated` (from Identity Service)
- `PaymentProcessed` (from Payment Service)
- `InvoiceGenerated` (from Billing Service)

---

## Service 3: Product Catalog Service

### Responsibility
Manages products/services, pricing, categories, and product metadata.

### Database Schema
```sql
-- Products (Items)
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    internal_number VARCHAR(50),
    name VARCHAR(200) NOT NULL,
    description TEXT,
    product_type VARCHAR(50) NOT NULL,
    has_decimals BOOLEAN DEFAULT false,
    percentage DECIMAL(22,10),
    gl_code VARCHAR(50),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version INT NOT NULL DEFAULT 0
);

-- Product Categories
CREATE TABLE product_categories (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    parent_category_id BIGINT REFERENCES product_categories(id),
    display_order INT
);

-- Product-Category Mapping
CREATE TABLE product_category_map (
    product_id BIGINT REFERENCES products(id),
    category_id BIGINT REFERENCES product_categories(id),
    PRIMARY KEY (product_id, category_id)
);

-- Product Prices
CREATE TABLE product_prices (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT REFERENCES products(id),
    currency_code VARCHAR(3) NOT NULL,
    price DECIMAL(22,10) NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE,
    price_model VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    UNIQUE(product_id, currency_code, valid_from)
);

-- Product Dependencies
CREATE TABLE product_dependencies (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT REFERENCES products(id),
    dependent_product_id BIGINT REFERENCES products(id),
    dependency_type VARCHAR(20) NOT NULL,
    minimum_quantity INT,
    maximum_quantity INT
);
```

### API Endpoints

```yaml
# Products
GET    /api/v1/products
POST   /api/v1/products
GET    /api/v1/products/{productId}
PUT    /api/v1/products/{productId}
DELETE /api/v1/products/{productId}
GET    /api/v1/products/{productId}/prices
POST   /api/v1/products/{productId}/prices
GET    /api/v1/products/{productId}/dependencies

# Categories
GET    /api/v1/categories
POST   /api/v1/categories
GET    /api/v1/categories/{categoryId}
PUT    /api/v1/categories/{categoryId}
DELETE /api/v1/categories/{categoryId}
GET    /api/v1/categories/{categoryId}/products

# Pricing
GET    /api/v1/products/{productId}/price
      ?currency=USD&date=2024-01-15
POST   /api/v1/pricing/calculate
      (bulk pricing calculation)
```

### Events Published
- `ProductCreated`
- `ProductUpdated`
- `ProductDeleted`
- `ProductPriceChanged`
- `ProductCategoryChanged`

---

## Service 4: Order Management Service

### Responsibility
Manages order lifecycle, subscriptions, order lines, and order changes.

### Database Schema
```sql
-- Orders
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    entity_id BIGINT NOT NULL,
    order_number VARCHAR(50) UNIQUE NOT NULL,
    order_type VARCHAR(20) NOT NULL,
    billing_type VARCHAR(20) NOT NULL,
    period_type VARCHAR(20),
    period_value INT,
    active_since DATE,
    active_until DATE,
    cycle_start DATE,
    next_billable_date DATE,
    currency_code VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    notes TEXT,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version INT NOT NULL DEFAULT 0
);

-- Order Lines
CREATE TABLE order_lines (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT REFERENCES orders(id),
    product_id BIGINT NOT NULL,
    description TEXT,
    quantity DECIMAL(22,10) NOT NULL,
    price DECIMAL(22,10) NOT NULL,
    amount DECIMAL(22,10) NOT NULL,
    use_item BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL
);

-- Order Changes
CREATE TABLE order_changes (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT REFERENCES orders(id),
    change_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    start_date DATE,
    end_date DATE,
    application_date DATE,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    applied_at TIMESTAMP
);

-- Order Change Lines
CREATE TABLE order_change_lines (
    id BIGSERIAL PRIMARY KEY,
    order_change_id BIGINT REFERENCES order_changes(id),
    product_id BIGINT NOT NULL,
    quantity DECIMAL(22,10),
    price DECIMAL(22,10),
    description TEXT
);
```

### API Endpoints

```yaml
# Orders
GET    /api/v1/orders
POST   /api/v1/orders
GET    /api/v1/orders/{orderId}
PUT    /api/v1/orders/{orderId}
DELETE /api/v1/orders/{orderId}
POST   /api/v1/orders/{orderId}/activate
POST   /api/v1/orders/{orderId}/suspend
POST   /api/v1/orders/{orderId}/cancel
GET    /api/v1/orders/{orderId}/lines
POST   /api/v1/orders/{orderId}/lines
DELETE /api/v1/orders/{orderId}/lines/{lineId}

# Order Changes
GET    /api/v1/orders/{orderId}/changes
POST   /api/v1/orders/{orderId}/changes
GET    /api/v1/order-changes/{changeId}
POST   /api/v1/order-changes/{changeId}/apply
POST   /api/v1/order-changes/{changeId}/reject

# Subscriptions
GET    /api/v1/customers/{customerId}/subscriptions
GET    /api/v1/subscriptions/{subscriptionId}
POST   /api/v1/subscriptions/{subscriptionId}/renew
POST   /api/v1/subscriptions/{subscriptionId}/upgrade
POST   /api/v1/subscriptions/{subscriptionId}/downgrade
```

### Events Published
- `OrderCreated`
- `OrderUpdated`
- `OrderActivated`
- `OrderSuspended`
- `OrderCancelled`
- `OrderLineAdded`
- `OrderLineRemoved`
- `SubscriptionRenewed`

### Events Consumed
- `CustomerCreated` (from Customer Service)
- `ProductPriceChanged` (from Product Catalog)
- `PaymentProcessed` (from Payment Service)

---

## Service 5: Billing Service

### Responsibility
Manages invoice generation, billing runs, prorating, and invoice lifecycle.

### Database Schema
```sql
-- Invoices
CREATE TABLE invoices (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    entity_id BIGINT NOT NULL,
    invoice_number VARCHAR(50) UNIQUE NOT NULL,
    billing_process_id BIGINT,
    invoice_date DATE NOT NULL,
    due_date DATE NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    total_amount DECIMAL(22,10) NOT NULL,
    balance DECIMAL(22,10) NOT NULL,
    carried_balance DECIMAL(22,10) DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    payment_attempts INT DEFAULT 0,
    is_review BOOLEAN DEFAULT false,
    customer_notes TEXT,
    last_reminder_date DATE,
    overdue_step INT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version INT NOT NULL DEFAULT 0
);

-- Invoice Lines
CREATE TABLE invoice_lines (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT REFERENCES invoices(id),
    order_id BIGINT,
    product_id BIGINT,
    line_type VARCHAR(20) NOT NULL,
    description TEXT NOT NULL,
    quantity DECIMAL(22,10),
    price DECIMAL(22,10),
    amount DECIMAL(22,10) NOT NULL,
    is_percentage BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL
);

-- Billing Processes
CREATE TABLE billing_processes (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    billing_date DATE NOT NULL,
    period_type VARCHAR(20) NOT NULL,
    period_value INT NOT NULL,
    is_review BOOLEAN DEFAULT false,
    status VARCHAR(20) NOT NULL,
    started_at TIMESTAMP,
    finished_at TIMESTAMP,
    invoices_generated INT DEFAULT 0,
    total_invoiced DECIMAL(22,10),
    created_at TIMESTAMP NOT NULL
);

-- Billing Configuration
CREATE TABLE billing_configurations (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    next_run_date DATE NOT NULL,
    period_type VARCHAR(20) NOT NULL,
    period_value INT NOT NULL,
    due_date_unit VARCHAR(10) NOT NULL,
    due_date_value INT NOT NULL,
    generate_report BOOLEAN DEFAULT true,
    auto_payment BOOLEAN DEFAULT false,
    invoice_date_process BOOLEAN DEFAULT true,
    maximum_periods INT DEFAULT 1,
    retries INT DEFAULT 0,
    days_for_retry INT
);
```

### API Endpoints

```yaml
# Invoices
GET    /api/v1/invoices
POST   /api/v1/invoices
GET    /api/v1/invoices/{invoiceId}
PUT    /api/v1/invoices/{invoiceId}
DELETE /api/v1/invoices/{invoiceId}
GET    /api/v1/invoices/{invoiceId}/lines
GET    /api/v1/invoices/{invoiceId}/pdf
POST   /api/v1/invoices/{invoiceId}/send
POST   /api/v1/invoices/{invoiceId}/remind

# Billing Process
GET    /api/v1/billing-processes
POST   /api/v1/billing-processes/run
GET    /api/v1/billing-processes/{processId}
GET    /api/v1/billing-processes/{processId}/invoices
POST   /api/v1/billing-processes/{processId}/review
POST   /api/v1/billing-processes/{processId}/approve

# Configuration
GET    /api/v1/billing-configuration
PUT    /api/v1/billing-configuration
```

### Events Published
- `InvoiceGenerated`
- `InvoiceUpdated`
- `InvoicePaid`
- `InvoiceOverdue`
- `BillingProcessStarted`
- `BillingProcessCompleted`

### Events Consumed
- `OrderCreated` (from Order Service)
- `OrderUpdated` (from Order Service)
- `PaymentProcessed` (from Payment Service)

---

## Service 6: Payment Service

### Responsibility
Manages payment processing, refunds, payment methods, and gateway integrations.

### Database Schema
```sql
-- Payments
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    entity_id BIGINT NOT NULL,
    payment_number VARCHAR(50) UNIQUE NOT NULL,
    amount DECIMAL(22,10) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_date DATE NOT NULL,
    is_refund BOOLEAN DEFAULT false,
    is_preauth BOOLEAN DEFAULT false,
    parent_payment_id BIGINT REFERENCES payments(id),
    status VARCHAR(20) NOT NULL,
    result_code VARCHAR(50),
    result_message TEXT,
    balance DECIMAL(22,10),
    notes TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version INT NOT NULL DEFAULT 0
);

-- Payment Methods
CREATE TABLE payment_methods (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    method_type VARCHAR(20) NOT NULL,
    is_default BOOLEAN DEFAULT false,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

-- Credit Cards
CREATE TABLE credit_cards (
    id BIGSERIAL PRIMARY KEY,
    payment_method_id BIGINT REFERENCES payment_methods(id),
    card_number_encrypted VARCHAR(100) NOT NULL,
    card_number_last4 VARCHAR(4) NOT NULL,
    card_type VARCHAR(20) NOT NULL,
    cardholder_name VARCHAR(150),
    expiry_month INT NOT NULL,
    expiry_year INT NOT NULL,
    gateway_token VARCHAR(100),
    created_at TIMESTAMP NOT NULL
);

-- ACH Details
CREATE TABLE ach_details (
    id BIGSERIAL PRIMARY KEY,
    payment_method_id BIGINT REFERENCES payment_methods(id),
    routing_number_encrypted VARCHAR(100) NOT NULL,
    account_number_encrypted VARCHAR(100) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    bank_name VARCHAR(100),
    account_holder_name VARCHAR(150),
    gateway_token VARCHAR(100),
    created_at TIMESTAMP NOT NULL
);

-- Payment Authorizations
CREATE TABLE payment_authorizations (
    id BIGSERIAL PRIMARY KEY,
    payment_id BIGINT REFERENCES payments(id),
    processor VARCHAR(50) NOT NULL,
    transaction_id VARCHAR(100),
    authorization_code VARCHAR(50),
    avs_code VARCHAR(20),
    cvv_code VARCHAR(20),
    response_code VARCHAR(50),
    response_message TEXT,
    created_at TIMESTAMP NOT NULL
);

-- Payment-Invoice Mapping
CREATE TABLE payment_invoices (
    id BIGSERIAL PRIMARY KEY,
    payment_id BIGINT REFERENCES payments(id),
    invoice_id BIGINT NOT NULL,
    amount DECIMAL(22,10) NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

### API Endpoints

```yaml
# Payments
GET    /api/v1/payments
POST   /api/v1/payments
GET    /api/v1/payments/{paymentId}
POST   /api/v1/payments/{paymentId}/refund
POST   /api/v1/payments/{paymentId}/void
GET    /api/v1/payments/{paymentId}/authorization

# Payment Methods
GET    /api/v1/customers/{customerId}/payment-methods
POST   /api/v1/customers/{customerId}/payment-methods
GET    /api/v1/payment-methods/{methodId}
PUT    /api/v1/payment-methods/{methodId}
DELETE /api/v1/payment-methods/{methodId}
POST   /api/v1/payment-methods/{methodId}/set-default

# Payment Processing
POST   /api/v1/payments/process
POST   /api/v1/payments/preauthorize
POST   /api/v1/payments/capture
POST   /api/v1/payments/batch-process

# Gateway Management
GET    /api/v1/payment-gateways
POST   /api/v1/payment-gateways/{gatewayId}/test
```

### Events Published
- `PaymentProcessed`
- `PaymentFailed`
- `PaymentRefunded`
- `PaymentVoided`
- `PaymentMethodAdded`
- `PaymentMethodRemoved`

### Events Consumed
- `InvoiceGenerated` (from Billing Service)
- `CustomerCreated` (from Customer Service)

---

## Service 7: Mediation Service (Telecom-specific)

### Responsibility
Processes CDRs (Call Detail Records), rates usage events, and generates usage charges.

### Database Schema
```sql
-- Mediation Configurations
CREATE TABLE mediation_configurations (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    pluggable_task_id BIGINT,
    create_orders BOOLEAN DEFAULT true,
    order_value INT DEFAULT 1,
    created_at TIMESTAMP NOT NULL
);

-- Mediation Processes
CREATE TABLE mediation_processes (
    id BIGSERIAL PRIMARY KEY,
    configuration_id BIGINT REFERENCES mediation_configurations(id),
    start_datetime TIMESTAMP NOT NULL,
    end_datetime TIMESTAMP,
    records_processed INT DEFAULT 0,
    records_failed INT DEFAULT 0,
    status VARCHAR(20) NOT NULL
);

-- Mediation Records
CREATE TABLE mediation_records (
    id BIGSERIAL PRIMARY KEY,
    process_id BIGINT REFERENCES mediation_processes(id),
    key_field VARCHAR(100),
    start_datetime TIMESTAMP,
    rating_result VARCHAR(50),
    order_id BIGINT,
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL
);

-- Mediation Record Lines
CREATE TABLE mediation_record_lines (
    id BIGSERIAL PRIMARY KEY,
    record_id BIGINT REFERENCES mediation_records(id),
    field_name VARCHAR(50) NOT NULL,
    field_value TEXT
);

-- Rate Cards
CREATE TABLE rate_cards (
    id BIGSERIAL PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    table_name VARCHAR(100),
    created_at TIMESTAMP NOT NULL
);
```

### API Endpoints

```yaml
# Mediation
POST   /api/v1/mediation/process
GET    /api/v1/mediation/processes
GET    /api/v1/mediation/processes/{processId}
GET    /api/v1/mediation/processes/{processId}/records
POST   /api/v1/mediation/upload-cdr
GET    /api/v1/mediation/records/{recordId}

# Configuration
GET    /api/v1/mediation/configurations
POST   /api/v1/mediation/configurations
GET    /api/v1/mediation/configurations/{configId}
PUT    /api/v1/mediation/configurations/{configId}

# Rate Cards
GET    /api/v1/rate-cards
POST   /api/v1/rate-cards
GET    /api/v1/rate-cards/{cardId}
PUT    /api/v1/rate-cards/{cardId}
```

### Events Published
- `MediationProcessStarted`
- `MediationProcessCompleted`
- `CDRProcessed`
- `CDRFailed`
- `UsageChargeCreated`

### Events Consumed
- `OrderCreated` (from Order Service)

---

## Service 8-12: Additional Services (Summary)

### Service 8: Partner Service
- Partner management, commissions, payouts
- Referral tracking

### Service 9: Notification Service
- Email, SMS notifications
- Template management
- Multi-language support

### Service 10: Reporting Service
- Report generation (JasperReports)
- Analytics dashboards
- Data exports

### Service 11: Discount Service
- Promotions, coupons
- Discount rules
- Campaign management

### Service 12: Configuration Service
- Entity/tenant configuration
- Meta-fields
- System preferences
- Feature flags

---

## Cross-Cutting Concerns

### API Gateway Configuration

```yaml
# Kong Gateway Configuration
services:
  - name: order-service
    url: http://order-service:8080
    routes:
      - name: orders-route
        paths:
          - /api/v1/orders
        methods:
          - GET
          - POST
          - PUT
          - DELETE
        plugins:
          - name: jwt
          - name: rate-limiting
            config:
              minute: 100
          - name: correlation-id
          - name: request-transformer
```

### Service Mesh (Istio)

```yaml
# Virtual Service for Order Service
apiVersion: networking.istio.io/v1beta1
kind: VirtualService
metadata:
  name: order-service
spec:
  hosts:
    - order-service
  http:
    - match:
        - headers:
            version:
              exact: v2
      route:
        - destination:
            host: order-service
            subset: v2
    - route:
        - destination:
            host: order-service
            subset: v1
```

### Distributed Tracing

```java
// Spring Boot Configuration
@Configuration
public class TracingConfig {
    @Bean
    public Tracer tracer() {
        return Configuration.fromEnv()
            .withServiceName("order-service")
            .withSampler(new ConstSampler(true))
            .getTracer();
    }
}
```

---

## Data Migration Scripts

### Example: Customer Data Migration

```sql
-- Extract from monolith
INSERT INTO new_customer_db.customers (
    id, user_id, entity_id, parent_customer_id,
    balance_type, dynamic_balance, credit_limit,
    status, created_at
)
SELECT 
    c.id, c.user_id, u.entity_id, c.parent_id,
    CASE c.balance_type 
        WHEN 1 THEN 'PREPAID'
        WHEN 2 THEN 'POSTPAID'
        ELSE 'CREDIT_LIMIT'
    END,
    c.dynamic_balance, c.credit_limit,
    CASE u.status_id
        WHEN 1 THEN 'ACTIVE'
        WHEN 2 THEN 'SUSPENDED'
        ELSE 'INACTIVE'
    END,
    u.create_datetime
FROM old_monolith_db.customer c
JOIN old_monolith_db.base_user u ON c.user_id = u.id
WHERE u.deleted = 0;
```

This specification provides a comprehensive blueprint for implementing each microservice with like-to-like parity from the legacy jBilling system.
