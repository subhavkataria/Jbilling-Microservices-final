# Phase 1: AWS Integration for Mediation Service

## Overview
This phase adds S3, SQS, and CloudWatch integration to the mediation service while keeping existing functionality intact.

## Features Added

### 1. S3 Integration
- Upload CDR files to S3 bucket
- Download files from S3 for processing
- Archive processed files to separate bucket
- Automatic lifecycle policies (90 days to Glacier)

### 2. SQS Queue
- Async processing via message queue
- Dead letter queue for failed messages
- Automatic retry (3 attempts)
- S3 event notifications trigger processing

### 3. CloudWatch Metrics
- Custom metrics: CDR processed count, error count
- Processing duration timer
- Automatic export to CloudWatch
- Dashboard-ready metrics

## Usage

### Local Development (Existing behavior - NO CHANGES)
```bash
cd mediation-service
mvn spring-boot:run
```
Existing endpoints work exactly as before:
- POST `/api/mediation/process/{configId}` - Upload and process immediately

### AWS Mode (New functionality)
```bash
# Set AWS profile
export AWS_PROFILE=your-profile
export SPRING_PROFILES_ACTIVE=aws

# Run with AWS enabled
mvn spring-boot:run
```

New endpoint available:
- POST `/api/mediation/process/aws/{configId}` - Upload to S3 and queue for async processing

### Configuration

**Local (default)**: `application.yml`
```yaml
aws:
  enabled: false  # AWS features disabled
```

**AWS**: `application-aws.yml`
```yaml
aws:
  enabled: true
  region: us-east-1
  s3:
    bucket-name: jbilling-mediation-cdr
    archive-bucket-name: jbilling-mediation-archive
  sqs:
    queue-url: https://sqs.us-east-1.amazonaws.com/123456789012/mediation-processing-queue
```

## AWS Deployment

### 1. Deploy CloudFormation Stack
```bash
cd aws
aws cloudformation create-stack \
  --stack-name jbilling-mediation \
  --template-body file://cloudformation-template.yml \
  --parameters ParameterKey=DBPassword,ParameterValue=YourPassword \
  --capabilities CAPABILITY_IAM
```

### 2. Get Stack Outputs
```bash
aws cloudformation describe-stacks \
  --stack-name jbilling-mediation \
  --query 'Stacks[0].Outputs'
```

### 3. Update Environment Variables
```bash
export S3_CDR_BUCKET=<MediationCDRBucket output>
export S3_ARCHIVE_BUCKET=<MediationArchiveBucket output>
export SQS_QUEUE_URL=<MediationQueueURL output>
export DB_HOST=<RDSEndpoint output>
```

### 4. Build and Deploy
```bash
cd mediation-service
mvn clean package
docker build -t mediation-service:latest .
# Push to ECR and deploy to ECS
```

## API Examples

### Existing Endpoint (Synchronous)
```bash
curl -X POST http://localhost:8082/api/mediation/process/1 \
  -F "file=@cdr-data.csv"
```
Response: Immediate processing result

### New AWS Endpoint (Asynchronous)
```bash
curl -X POST http://localhost:8082/api/mediation/process/aws/1 \
  -F "file=@cdr-data.csv"
```
Response: `"File uploaded to S3 and queued for processing: cdr/config-1/20240115-143022-cdr-data.csv"`

## CloudWatch Metrics

Available metrics in namespace `JBilling/Mediation`:
- `mediation.cdr.processed` - Counter of processed files
- `mediation.cdr.errors` - Counter of errors
- `mediation.processing.duration` - Processing time
- `mediation.cdr.records` - Number of records in last file

## Monitoring

### Health Check
```bash
curl http://localhost:8082/actuator/health
```

### Metrics Endpoint
```bash
curl http://localhost:8082/actuator/metrics
curl http://localhost:8082/actuator/prometheus
```

### CloudWatch Dashboard
Create dashboard with:
- CDR processing rate
- Error rate
- Processing duration (p50, p95, p99)
- Queue depth

## Cost Optimization

### S3
- Standard storage for active files
- Glacier after 90 days
- Deep Archive after 180 days (archive bucket)

### SQS
- Pay per request
- Long polling reduces costs
- Dead letter queue prevents infinite retries

### CloudWatch
- 1-minute metric resolution
- Custom metrics: $0.30 per metric/month
- Estimated: ~$5/month for basic monitoring

## Backward Compatibility

✅ All existing code works without changes
✅ Existing endpoints unchanged
✅ AWS features opt-in via configuration
✅ No breaking changes to API
✅ Local development unaffected

## Next Steps (Phase 2)

- Secrets Manager for configuration
- ElastiCache Redis for caching
- EventBridge for scheduled processing
- Lambda for file validation
