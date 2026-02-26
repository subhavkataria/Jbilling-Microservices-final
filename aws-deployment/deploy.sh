#!/bin/bash

# Configuration
AWS_REGION="us-east-1"
AWS_ACCOUNT_ID="<YOUR_AWS_ACCOUNT_ID>"
ECR_REPO_GATEWAY="api-gateway"
ECR_REPO_CUSTOMER="customer-service"
ECR_REPO_PRODUCT="product-catalog-service"
ECS_CLUSTER="jbilling-cluster"

# Build and push API Gateway
echo "Building API Gateway..."
cd ../../services/api-gateway
docker build -t ${ECR_REPO_GATEWAY}:latest .
docker tag ${ECR_REPO_GATEWAY}:latest ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPO_GATEWAY}:latest

echo "Pushing API Gateway to ECR..."
aws ecr get-login-password --region ${AWS_REGION} | docker login --username AWS --password-stdin ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com
docker push ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPO_GATEWAY}:latest

# Build and push Customer Service
echo "Building Customer Service..."
cd ../../services/customer-service
docker build -t ${ECR_REPO_CUSTOMER}:latest .
docker tag ${ECR_REPO_CUSTOMER}:latest ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPO_CUSTOMER}:latest

echo "Pushing Customer Service to ECR..."
aws ecr get-login-password --region ${AWS_REGION} | docker login --username AWS --password-stdin ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com
docker push ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPO_CUSTOMER}:latest

# Build and push Product Catalog Service
echo "Building Product Catalog Service..."
cd ../product-catalog-service
docker build -t ${ECR_REPO_PRODUCT}:latest .
docker tag ${ECR_REPO_PRODUCT}:latest ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPO_PRODUCT}:latest

echo "Pushing Product Catalog Service to ECR..."
docker push ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPO_PRODUCT}:latest

# Update ECS services
echo "Updating ECS services..."
aws ecs update-service --cluster ${ECS_CLUSTER} --service api-gateway --force-new-deployment --region ${AWS_REGION}
aws ecs update-service --cluster ${ECS_CLUSTER} --service customer-service --force-new-deployment --region ${AWS_REGION}
aws ecs update-service --cluster ${ECS_CLUSTER} --service product-catalog-service --force-new-deployment --region ${AWS_REGION}

echo "Deployment complete!"
