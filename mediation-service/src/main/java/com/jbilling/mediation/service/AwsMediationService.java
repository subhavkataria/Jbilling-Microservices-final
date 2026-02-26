package com.jbilling.mediation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@ConditionalOnProperty(name = "aws.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class AwsMediationService {
    
    private final S3Service s3Service;
    private final SqsService sqsService;
    private final CloudWatchMetricsService metricsService;
    
    public String processCDRFileAsync(Integer configId, MultipartFile file) {
        try {
            // Upload to S3
            String s3Key = s3Service.uploadCDRFile(file, configId);
            
            // Send message to SQS for async processing
            sqsService.sendProcessingMessage(configId, s3Key);
            
            log.info("CDR file queued for processing: config={}, s3Key={}", configId, s3Key);
            return "File uploaded to S3 and queued for processing: " + s3Key;
        } catch (Exception e) {
            metricsService.recordCDRError();
            log.error("Failed to process CDR file via AWS", e);
            throw new RuntimeException("AWS processing failed", e);
        }
    }
}
