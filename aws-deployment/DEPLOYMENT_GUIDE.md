# Phase 1 Deployment Guide - Customer & Product Catalog Services

## Overview
This guide covers deploying the extracted Customer and Product Catalog microservices to AWS.

## Prerequisites
- AWS Account with appropriate permissions
- AWS CLI configured
- Docker installed
- Java 21 installed
- Maven installed
- Node.js 18+ (for Angular)

## Architecture
```
┌─────────────────────────────────────────────────────┐
│              Application Load Balancer              │
│         (ALB with path-based routing)               │
└─────────────────────────────────────────────────────┘
                        │
        ┌───────────────┴───────────────┐
        │                               │
┌───────▼────────┐              ┌──────▼──────────┐
│ Customer       │              │ Product Catalog │
│ Service        │              │ Service         │
│ (ECS Fargate)  │              │ (ECS Fargate)   │
│ Port: 8081     │              │ Port: 8082      │
└────────────────┘              └─────────────────┘
        │                               │
        └───────────────┬───────────────┘
                        │
                ┌───────▼────────┐
                │   RDS          │
                │   PostgreSQL   │
                │   (Legacy DB)  │
                └────────────────┘
```

## Step 1: Setup AWS Infrastructure

### 1.1 Create VPC and Subnets
```bash
# Create VPC
aws ec2 create-vpc --cidr-block 10.0.0.0/16 --tag-specifications 'ResourceType=vpc,Tags=[{Key=Name,Value=jbilling-vpc}]'

# Create public subnets (for ALB)
aws ec2 create-subnet --vpc-id <VPC_ID> --cidr-block 10.0.1.0/24 --availability-zone us-east-1a
aws ec2 create-subnet --vpc-id <VPC_ID> --cidr-block 10.0.2.0/24 --availability-zone us-east-1b

# Create private subnets (for ECS)
aws ec2 create-subnet --vpc-id <VPC_ID> --cidr-block 10.0.10.0/24 --availability-zone us-east-1a
aws ec2 create-subnet --vpc-id <VPC_ID> --cidr-block 10.0.11.0/24 --availability-zone us-east-1b
```

### 1.2 Create RDS PostgreSQL (Using existing legacy database)
```bash
# If migrating existing database to RDS
aws rds create-db-instance \
  --db-instance-identifier jbilling-db \
  --db-instance-class db.t3.medium \
  --engine postgres \
  --engine-version 14.7 \
  --master-username jbilling \
  --master-user-password <PASSWORD> \
  --allocated-storage 100 \
  --vpc-security-group-ids <SG_ID> \
  --db-subnet-group-name <SUBNET_GROUP>
```

### 1.3 Create ECR Repositories
```bash
aws ecr create-repository --repository-name customer-service --region us-east-1
aws ecr create-repository --repository-name product-catalog-service --region us-east-1
```

### 1.4 Create ECS Cluster
```bash
aws ecs create-cluster --cluster-name jbilling-cluster --region us-east-1
```

### 1.5 Create Application Load Balancer
```bash
# Create ALB
aws elbv2 create-load-balancer \
  --name jbilling-alb \
  --subnets <PUBLIC_SUBNET_1> <PUBLIC_SUBNET_2> \
  --security-groups <ALB_SG> \
  --scheme internet-facing

# Create target groups
aws elbv2 create-target-group \
  --name customer-service-tg \
  --protocol HTTP \
  --port 8081 \
  --vpc-id <VPC_ID> \
  --target-type ip \
  --health-check-path /actuator/health

aws elbv2 create-target-group \
  --name product-catalog-tg \
  --protocol HTTP \
  --port 8082 \
  --vpc-id <VPC_ID> \
  --target-type ip \
  --health-check-path /actuator/health

# Create listener rules
aws elbv2 create-listener \
  --load-balancer-arn <ALB_ARN> \
  --protocol HTTP \
  --port 80 \
  --default-actions Type=forward,TargetGroupArn=<CUSTOMER_TG_ARN>

aws elbv2 create-rule \
  --listener-arn <LISTENER_ARN> \
  --priority 1 \
  --conditions Field=path-pattern,Values='/api/v1/products*' \
  --actions Type=forward,TargetGroupArn=<PRODUCT_TG_ARN>
```

## Step 2: Build and Deploy Services

### 2.1 Build Customer Service
```bash
cd services/customer-service
mvn clean package -DskipTests
docker build -t customer-service:latest .
```

### 2.2 Build Product Catalog Service
```bash
cd ../product-catalog-service
mvn clean package -DskipTests
docker build -t product-catalog-service:latest .
```

### 2.3 Push to ECR
```bash
# Login to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com

# Tag and push Customer Service
docker tag customer-service:latest <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/customer-service:latest
docker push <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/customer-service:latest

# Tag and push Product Catalog Service
docker tag product-catalog-service:latest <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/product-catalog-service:latest
docker push <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/product-catalog-service:latest
```

### 2.4 Create ECS Services
```bash
# Register task definitions
aws ecs register-task-definition --cli-input-json file://aws-deployment/customer-service/task-definition.json
aws ecs register-task-definition --cli-input-json file://aws-deployment/product-catalog-service/task-definition.json

# Create services
aws ecs create-service \
  --cluster jbilling-cluster \
  --service-name customer-service \
  --task-definition customer-service \
  --desired-count 2 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[<PRIVATE_SUBNET_1>,<PRIVATE_SUBNET_2>],securityGroups=[<ECS_SG>],assignPublicIp=DISABLED}" \
  --load-balancers targetGroupArn=<CUSTOMER_TG_ARN>,containerName=customer-service,containerPort=8081

aws ecs create-service \
  --cluster jbilling-cluster \
  --service-name product-catalog-service \
  --task-definition product-catalog-service \
  --desired-count 2 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[<PRIVATE_SUBNET_1>,<PRIVATE_SUBNET_2>],securityGroups=[<ECS_SG>],assignPublicIp=DISABLED}" \
  --load-balancers targetGroupArn=<PRODUCT_TG_ARN>,containerName=product-catalog-service,containerPort=8082
```

## Step 3: Deploy Angular Frontend

### 3.1 Build Angular App
```bash
cd frontend/customer-app
npm install
npm run build
```

### 3.2 Deploy to S3 + CloudFront
```bash
# Create S3 bucket
aws s3 mb s3://jbilling-frontend

# Upload build files
aws s3 sync dist/ s3://jbilling-frontend --acl public-read

# Create CloudFront distribution
aws cloudfront create-distribution \
  --origin-domain-name jbilling-frontend.s3.amazonaws.com \
  --default-root-object index.html
```

## Step 4: Configure API Gateway (Optional)

```bash
# Create API Gateway REST API
aws apigateway create-rest-api --name jbilling-api --region us-east-1

# Configure VPC Link to ALB
aws apigateway create-vpc-link \
  --name jbilling-vpc-link \
  --target-arns <ALB_ARN>
```

## Step 5: Testing

### 5.1 Test Customer Service
```bash
# Get ALB DNS
ALB_DNS=$(aws elbv2 describe-load-balancers --names jbilling-alb --query 'LoadBalancers[0].DNSName' --output text)

# Test endpoints
curl http://${ALB_DNS}/api/v1/customers
curl http://${ALB_DNS}/api/v1/customers/1
```

### 5.2 Test Product Catalog Service
```bash
curl http://${ALB_DNS}/api/v1/products
curl http://${ALB_DNS}/api/v1/products/1
```

## Step 6: Monitoring

### 6.1 CloudWatch Logs
```bash
# View logs
aws logs tail /ecs/customer-service --follow
aws logs tail /ecs/product-catalog-service --follow
```

### 6.2 CloudWatch Metrics
- Monitor ECS service CPU/Memory
- Monitor ALB request count
- Monitor RDS connections

## Step 7: Auto Scaling

```bash
# Configure auto-scaling for Customer Service
aws application-autoscaling register-scalable-target \
  --service-namespace ecs \
  --resource-id service/jbilling-cluster/customer-service \
  --scalable-dimension ecs:service:DesiredCount \
  --min-capacity 2 \
  --max-capacity 10

aws application-autoscaling put-scaling-policy \
  --service-namespace ecs \
  --resource-id service/jbilling-cluster/customer-service \
  --scalable-dimension ecs:service:DesiredCount \
  --policy-name cpu-scaling \
  --policy-type TargetTrackingScaling \
  --target-tracking-scaling-policy-configuration file://scaling-policy.json
```

## Cost Estimation (Monthly)

| Resource | Configuration | Cost |
|----------|--------------|------|
| ECS Fargate (2 services × 2 tasks) | 0.5 vCPU, 1GB RAM | ~$60 |
| RDS PostgreSQL | db.t3.medium | ~$70 |
| Application Load Balancer | Standard | ~$25 |
| Data Transfer | 100GB | ~$10 |
| CloudWatch Logs | 10GB | ~$5 |
| **Total** | | **~$170/month** |

## Rollback Procedure

```bash
# Rollback to previous task definition
aws ecs update-service \
  --cluster jbilling-cluster \
  --service customer-service \
  --task-definition customer-service:1

# Or scale down to 0 and route to legacy
aws ecs update-service \
  --cluster jbilling-cluster \
  --service customer-service \
  --desired-count 0
```

## Traffic Migration Strategy

### Week 1: 10% Traffic
- Update ALB listener rules to route 10% traffic to new services
- Monitor error rates and performance

### Week 2-3: 25% Traffic
- Increase to 25% if no issues

### Week 4-5: 50% Traffic
- Increase to 50%

### Week 6-7: 100% Traffic
- Full cutover to microservices

## Troubleshooting

### Service won't start
```bash
# Check task logs
aws ecs describe-tasks --cluster jbilling-cluster --tasks <TASK_ARN>

# Check CloudWatch logs
aws logs tail /ecs/customer-service --follow
```

### Database connection issues
- Verify security group allows ECS to RDS
- Check RDS endpoint in environment variables
- Verify credentials in Secrets Manager

### High latency
- Check RDS performance insights
- Review ECS task CPU/Memory metrics
- Enable X-Ray tracing

## Next Steps (Phase 2)

1. Implement API Gateway for unified endpoint
2. Add Redis caching layer
3. Implement Kafka for event streaming
4. Deploy Order, Billing, Payment services
5. Implement service mesh (AWS App Mesh)

## Support

For issues or questions:
- Check CloudWatch Logs
- Review ECS service events
- Contact DevOps team
