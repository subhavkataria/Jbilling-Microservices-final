# Configuration Guide - YAML Format

## Overview
All services use `application.yml` for configuration instead of `.properties` files.

## Customer Service Configuration

### application.yml
```yaml
spring:
  application:
    name: customer-service
  datasource:
    url: jdbc:postgresql://localhost:5432/jbilling
    username: jbilling
    password: jbilling
  jpa:
    hibernate:
      ddl-auto: none
    show-sql: false

server:
  port: 8081

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
```

### Environment-Specific Configuration
Create `application-dev.yml`, `application-prod.yml` as needed:

```yaml
# application-prod.yml
spring:
  datasource:
    url: jdbc:postgresql://prod-db.example.com:5432/jbilling
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
```

Run with: `java -jar customer-service.jar --spring.profiles.active=prod`

## Product Catalog Service Configuration

### application.yml
```yaml
spring:
  application:
    name: product-catalog-service
  datasource:
    url: jdbc:postgresql://localhost:5432/jbilling
    username: jbilling
    password: jbilling
  jpa:
    hibernate:
      ddl-auto: none
    show-sql: false

server:
  port: 8082

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
```

## API Gateway Configuration

### application.yml (Local Development)
```yaml
spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      routes:
        - id: customer-service
          uri: http://localhost:8081
          predicates:
            - Path=/api/v1/customers/**,/api/v1/contacts/**
          filters:
            - name: CircuitBreaker
              args:
                name: customer-cb
                fallbackUri: forward:/fallback/customer
            - name: Retry
              args:
                retries: 3
                statuses: BAD_GATEWAY
        - id: product-catalog-service
          uri: http://localhost:8082
          predicates:
            - Path=/api/v1/products/**
          filters:
            - name: CircuitBreaker
              args:
                name: product-cb
                fallbackUri: forward:/fallback/product
            - name: Retry
              args:
                retries: 3
                statuses: BAD_GATEWAY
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

server:
  port: 8080

resilience4j:
  circuitbreaker:
    instances:
      customer-cb:
        sliding-window-size: 10
        failure-rate-threshold: 50
        wait-duration-in-open-state: 10s
      product-cb:
        sliding-window-size: 10
        failure-rate-threshold: 50
        wait-duration-in-open-state: 10s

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

logging:
  level:
    org.springframework.cloud.gateway: DEBUG
```

### application-aws.yml (AWS Deployment)
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: customer-service
          uri: http://customer-service.jbilling.local:8081
          predicates:
            - Path=/api/v1/customers/**,/api/v1/contacts/**
          filters:
            - name: CircuitBreaker
              args:
                name: customer-cb
                fallbackUri: forward:/fallback/customer
            - name: Retry
              args:
                retries: 3
                statuses: BAD_GATEWAY
        - id: product-catalog-service
          uri: http://product-catalog-service.jbilling.local:8082
          predicates:
            - Path=/api/v1/products/**
          filters:
            - name: CircuitBreaker
              args:
                name: product-cb
                fallbackUri: forward:/fallback/product
            - name: Retry
              args:
                retries: 3
                statuses: BAD_GATEWAY
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: "*"
            allowed-methods:
              - GET
              - POST
              - PUT
              - DELETE
              - OPTIONS
            allowed-headers: "*"
```

## Environment Variables

### Using Environment Variables in YAML
```yaml
spring:
  datasource:
    url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/jbilling}
    username: ${DATABASE_USERNAME:jbilling}
    password: ${DATABASE_PASSWORD:jbilling}
```

### Setting Environment Variables

#### Windows
```cmd
set DATABASE_URL=jdbc:postgresql://prod-db:5432/jbilling
set DATABASE_USERNAME=prod_user
set DATABASE_PASSWORD=prod_pass
java -jar customer-service.jar
```

#### Linux/Mac
```bash
export DATABASE_URL=jdbc:postgresql://prod-db:5432/jbilling
export DATABASE_USERNAME=prod_user
export DATABASE_PASSWORD=prod_pass
java -jar customer-service.jar
```

#### Docker
```bash
docker run -e DATABASE_URL=jdbc:postgresql://prod-db:5432/jbilling \
           -e DATABASE_USERNAME=prod_user \
           -e DATABASE_PASSWORD=prod_pass \
           customer-service:latest
```

## Profile-Specific Configuration

### Create Multiple Profiles

#### application.yml (default)
```yaml
spring:
  application:
    name: customer-service
  profiles:
    active: dev
```

#### application-dev.yml
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/jbilling
    username: dev_user
    password: dev_pass
  jpa:
    show-sql: true

logging:
  level:
    root: DEBUG
```

#### application-prod.yml
```yaml
spring:
  datasource:
    url: jdbc:postgresql://prod-db.example.com:5432/jbilling
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    show-sql: false

logging:
  level:
    root: INFO
```

### Activate Profile
```bash
# Command line
java -jar customer-service.jar --spring.profiles.active=prod

# Environment variable
export SPRING_PROFILES_ACTIVE=prod
java -jar customer-service.jar

# In application.yml
spring:
  profiles:
    active: prod
```

## AWS ECS Configuration

### Task Definition Environment Variables
```json
{
  "environment": [
    {
      "name": "SPRING_PROFILES_ACTIVE",
      "value": "aws"
    },
    {
      "name": "SPRING_DATASOURCE_URL",
      "value": "jdbc:postgresql://rds-endpoint:5432/jbilling"
    }
  ],
  "secrets": [
    {
      "name": "SPRING_DATASOURCE_PASSWORD",
      "valueFrom": "arn:aws:secretsmanager:region:account:secret:db-password"
    }
  ]
}
```

## Configuration Precedence

Spring Boot loads configuration in this order (highest to lowest priority):

1. Command line arguments: `--server.port=9090`
2. Environment variables: `SERVER_PORT=9090`
3. Profile-specific YAML: `application-prod.yml`
4. Default YAML: `application.yml`

## Common Configuration Patterns

### Database Connection Pool
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### Logging Configuration
```yaml
logging:
  level:
    root: INFO
    com.jbilling: DEBUG
    org.springframework.web: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
  file:
    name: logs/application.log
```

### Actuator Configuration
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
      base-path: /actuator
  endpoint:
    health:
      show-details: always
      show-components: always
  metrics:
    export:
      prometheus:
        enabled: true
```

## Validation

### Validate YAML Syntax
Use online YAML validators or:
```bash
# Using yamllint (install first)
yamllint application.yml
```

### Test Configuration
```bash
# Print effective configuration
java -jar customer-service.jar --debug

# Check specific property
java -jar customer-service.jar --spring.config.location=application.yml
```

## Best Practices

1. **Use Environment Variables for Secrets**
   ```yaml
   password: ${DB_PASSWORD}
   ```

2. **Provide Default Values**
   ```yaml
   url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/jbilling}
   ```

3. **Use Profiles for Environments**
   - `application-dev.yml`
   - `application-test.yml`
   - `application-prod.yml`

4. **Keep Sensitive Data Out of Git**
   - Add `application-local.yml` to `.gitignore`
   - Use AWS Secrets Manager or Vault

5. **Document Configuration**
   - Add comments in YAML
   - Maintain separate config guide

## Troubleshooting

### Configuration Not Loading
```bash
# Check if file exists
ls -la src/main/resources/application.yml

# Verify YAML syntax
yamllint application.yml

# Check Spring Boot logs
java -jar app.jar --debug
```

### Profile Not Activating
```bash
# Verify profile name
java -jar app.jar --spring.profiles.active=aws

# Check logs for active profile
# Look for: "The following profiles are active: aws"
```

### Property Not Overriding
```bash
# Check precedence order
# Command line > Environment > Profile > Default

# Use specific property
java -jar app.jar --spring.datasource.url=jdbc:postgresql://...
```

---

**Note:** All services now use YAML configuration for better readability and structure.
