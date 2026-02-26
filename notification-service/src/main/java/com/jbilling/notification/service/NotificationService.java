package com.jbilling.notification.service;

import com.jbilling.notification.dto.NotificationDTO;
import com.jbilling.notification.entity.NotificationMessage;
import com.jbilling.notification.repository.NotificationMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationMessageRepository messageRepository;
    private final JavaMailSender mailSender;
    
    @Async
    @Transactional
    public void sendNotification(NotificationDTO notification) {
        log.info("Sending notification type {} to {}", notification.getTypeId(), notification.getRecipient());
        
        NotificationMessage template = messageRepository
            .findByTypeIdAndEntityIdAndLanguageId(
                notification.getTypeId(), 
                notification.getEntityId(), 
                notification.getLanguageId())
            .orElse(null);
        
        String subject = notification.getSubject();
        String body = notification.getBody();
        
        if (notification.getParameters() != null) {
            for (Map.Entry<String, Object> entry : notification.getParameters().entrySet()) {
                String placeholder = "${" + entry.getKey() + "}";
                String value = String.valueOf(entry.getValue());
                subject = subject.replace(placeholder, value);
                body = body.replace(placeholder, value);
            }
        }
        
        if ("EMAIL".equals(notification.getMediumType())) {
            sendEmail(notification.getRecipient(), subject, body);
        }
        
        log.info("Notification sent successfully");
    }
    
    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@jbilling.com");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send email", e);
        }
    }
    
    @Transactional(readOnly = true)
    public List<NotificationMessage> getNotificationTemplates(Integer entityId) {
        return messageRepository.findByEntityId(entityId);
    }
    
    @Transactional
    public NotificationMessage createTemplate(NotificationMessage template) {
        return messageRepository.save(template);
    }
    
    @Transactional
    public NotificationMessage updateTemplate(Integer id, NotificationMessage template) {
        NotificationMessage existing = messageRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Template not found"));
        existing.setUseFlag(template.getUseFlag());
        return messageRepository.save(existing);
    }
}
