# Properties to YAML Migration Guide

## Why YAML?

### Benefits
- ✅ Better readability and structure
- ✅ Hierarchical configuration
- ✅ Less repetition
- ✅ Support for lists and complex objects
- ✅ Comments support
- ✅ Industry standard

## Conversion Examples

### Simple Properties

#### Before (application.properties)
```properties
spring.application.name=customer-service
server.port=8081
```

#### After (application.yml)
```yaml
spring:
  application:
    name: customer-service

server:
  port: 8081
```

### Database Configuration

#### Before
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/jbilling
spring.datasource.username=jbilling
spring.datasource.password=jbilling
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=false
```

#### After
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/jbilling
    username: jbilling
    password: jbilling
  jpa:
    hibernate:
      ddl-auto: none
    show-sql: false
```

### Gateway Routes

#### Before
```properties
spring.cloud.gateway.routes[0].id=customer-service
spring.cloud.gateway.routes[0].uri=http://localhost:8081
spring.cloud.gateway.routes[0].predicates[0]=Path=/api/v1/customers/**
spring.cloud.gateway.routes[0].filters[0]=CircuitBreaker=customer-cb

spring.cloud.gateway.routes[1].id=product-catalog-service
spring.cloud.gateway.routes[1].uri=http://localhost:8082
spring.cloud.gateway.routes[1].predicates[0]=Path=/api/v1/products/**
spring.cloud.gateway.routes[1].filters[0]=CircuitBreaker=product-cb
```

#### After
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: customer-service
          uri: http://localhost:8081
          predicates:
            - Path=/api/v1/customers/**
          filters:
            - name: CircuitBreaker
              args:
                name: customer-cb
        - id: product-catalog-service
          uri: http://localhost:8082
          predicates:
            - Path=/api/v1/products/**
          filters:
            - name: CircuitBreaker
              args:
                name: product-cb
```

### CORS Configuration

#### Before
```properties
spring.cloud.gateway.globalcors.cors-configurations.[/**].allowed-origins=http://localhost:4200
spring.cloud.gateway.globalcors.cors-configurations.[/**].allowed-methods=GET,POST,PUT,DELETE,OPTIONS
spring.cloud.gateway.globalcors.cors-configurations.[/**].allowed-headers=*
spring.cloud.gateway.globalcors.cors-configurations.[/**].allow-credentials=true
```

#### After
```yaml
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: "http://localhost:4200"
            allowed-methods:
              - GET
              - POST
              - PUT
              - DELETE
              - OPTIONS
            allowed-headers: "*"
            allow-credentials: true
```

### Circuit Breaker

#### Before
```properties
resilience4j.circuitbreaker.instances.customer-cb.sliding-window-size=10
resilience4j.circuitbreaker.instances.customer-cb.failure-rate-threshold=50
resilience4j.circuitbreaker.instances.customer-cb.wait-duration-in-open-state=10000
```

#### After
```yaml
resilience4j:
  circuitbreaker:
    instances:
      customer-cb:
        sliding-window-size: 10
        failure-rate-threshold: 50
        wait-duration-in-open-state: 10s
```

### Management Endpoints

#### Before
```properties
management.endpoints.web.exposure.include=health,info,metrics,gateway
management.endpoint.health.show-details=always
management.endpoint.gateway.enabled=true
```

#### After
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,gateway
  endpoint:
    health:
      show-details: always
    gateway:
      enabled: true
```

## Conversion Rules

### 1. Dots to Hierarchy
```properties
a.b.c=value
```
becomes
```yaml
a:
  b:
    c: value
```

### 2. Arrays/Lists
```properties
list[0]=item1
list[1]=item2
```
becomes
```yaml
list:
  - item1
  - item2
```

### 3. Maps
```properties
map.key1=value1
map.key2=value2
```
becomes
```yaml
map:
  key1: value1
  key2: value2
```

### 4. Special Characters
```properties
key.[/**]=value
```
becomes
```yaml
key:
  '[/**]': value
```

### 5. Multiline Values
```yaml
description: |
  This is a multiline
  description that spans
  multiple lines
```

## Common Pitfalls

### 1. Indentation
❌ Wrong:
```yaml
spring:
application:
  name: customer-service
```

✅ Correct:
```yaml
spring:
  application:
    name: customer-service
```

### 2. Quotes
Use quotes for special characters:
```yaml
allowed-origins: "http://localhost:4200"
path: '[/**]'
```

### 3. Boolean Values
```yaml
enabled: true   # or false, not "true"
```

### 4. Numbers
```yaml
port: 8080      # number, not "8080"
timeout: 10s    # duration with unit
```

## Migration Steps

### Step 1: Backup
```bash
cp application.properties application.properties.backup
```

### Step 2: Create YAML
```bash
touch application.yml
```

### Step 3: Convert Content
Use online converters or manual conversion following rules above.

### Step 4: Test
```bash
mvn spring-boot:run
# Verify all properties loaded correctly
```

### Step 5: Remove Old File
```bash
rm application.properties
```

## Validation Tools

### Online Converters
- https://www.convertsimple.com/convert-properties-to-yaml/
- https://mageddo.github.io/tools/yaml-converter

### YAML Validators
- https://www.yamllint.com/
- https://jsonformatter.org/yaml-validator

### Command Line
```bash
# Install yamllint
pip install yamllint

# Validate
yamllint application.yml
```

## Testing Configuration

### Print Effective Configuration
```bash
java -jar app.jar --debug | grep "application.yml"
```

### Verify Specific Property
```bash
java -jar app.jar --spring.config.location=application.yml \
  --logging.level.org.springframework.boot.context.config=DEBUG
```

## All Services Updated

### ✅ Customer Service
- `application.properties` → `application.yml`

### ✅ Product Catalog Service
- `application.properties` → `application.yml`

### ✅ API Gateway
- `application.properties` → `application.yml`
- `application-aws.properties` → `application-aws.yml`

## Quick Reference

| Properties | YAML |
|------------|------|
| `a.b.c=value` | `a:\n  b:\n    c: value` |
| `list[0]=item` | `list:\n  - item` |
| `map.key=value` | `map:\n  key: value` |
| `port=8080` | `port: 8080` |
| `enabled=true` | `enabled: true` |

---

**Migration Status:** ✅ Complete

All services now use YAML configuration for better maintainability.
