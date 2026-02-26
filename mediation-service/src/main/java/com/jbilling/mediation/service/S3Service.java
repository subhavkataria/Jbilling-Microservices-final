package com.jbilling.mediation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@ConditionalOnProperty(name = "aws.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class S3Service {
    
    private final S3Client s3Client;
    
    @Value("${aws.s3.bucket-name}")
    private String bucketName;
    
    @Value("${aws.s3.archive-bucket-name}")
    private String archiveBucketName;
    
    public String uploadCDRFile(MultipartFile file, Integer configId) {
        try {
            String key = generateS3Key(configId, file.getOriginalFilename());
            
            s3Client.putObject(
                PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .build(),
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
            );
            
            log.info("Uploaded CDR file to S3: {}", key);
            return key;
        } catch (Exception e) {
            log.error("Failed to upload file to S3", e);
            throw new RuntimeException("S3 upload failed", e);
        }
    }
    
    public InputStream downloadCDRFile(String key) {
        try {
            return s3Client.getObject(
                GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build()
            );
        } catch (Exception e) {
            log.error("Failed to download file from S3: {}", key, e);
            throw new RuntimeException("S3 download failed", e);
        }
    }
    
    public void archiveCDRFile(String key) {
        try {
            s3Client.copyObject(
                CopyObjectRequest.builder()
                    .sourceBucket(bucketName)
                    .sourceKey(key)
                    .destinationBucket(archiveBucketName)
                    .destinationKey(key)
                    .build()
            );
            
            s3Client.deleteObject(
                DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build()
            );
            
            log.info("Archived CDR file: {}", key);
        } catch (Exception e) {
            log.error("Failed to archive file: {}", key, e);
        }
    }
    
    private String generateS3Key(Integer configId, String filename) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        return String.format("cdr/config-%d/%s-%s", configId, timestamp, filename);
    }
}
