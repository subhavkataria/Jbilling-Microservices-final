package com.jbilling.mediation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.HashMap;
import java.util.Map;

@Service
@ConditionalOnProperty(name = "aws.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class SqsService {
    
    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${aws.sqs.queue-url}")
    private String queueUrl;
    
    public void sendProcessingMessage(Integer configId, String s3Key) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("configId", configId);
            message.put("s3Key", s3Key);
            message.put("timestamp", System.currentTimeMillis());
            
            String messageBody = objectMapper.writeValueAsString(message);
            
            sqsClient.sendMessage(
                SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(messageBody)
                    .build()
            );
            
            log.info("Sent SQS message for config {} and file {}", configId, s3Key);
        } catch (Exception e) {
            log.error("Failed to send SQS message", e);
            throw new RuntimeException("SQS send failed", e);
        }
    }
    
    public Message receiveMessage() {
        try {
            ReceiveMessageResponse response = sqsClient.receiveMessage(
                ReceiveMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .maxNumberOfMessages(1)
                    .waitTimeSeconds(10)
                    .build()
            );
            
            return response.messages().isEmpty() ? null : response.messages().get(0);
        } catch (Exception e) {
            log.error("Failed to receive SQS message", e);
            return null;
        }
    }
    
    public void deleteMessage(String receiptHandle) {
        try {
            sqsClient.deleteMessage(
                DeleteMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .receiptHandle(receiptHandle)
                    .build()
            );
        } catch (Exception e) {
            log.error("Failed to delete SQS message", e);
        }
    }
}
