package com.jbilling.notification.controller;

import com.jbilling.notification.dto.NotificationDTO;
import com.jbilling.notification.entity.NotificationMessage;
import com.jbilling.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @PostMapping("/send")
    public ResponseEntity<Void> sendNotification(@RequestBody NotificationDTO notification) {
        notificationService.sendNotification(notification);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/templates/{entityId}")
    public ResponseEntity<List<NotificationMessage>> getTemplates(@PathVariable Integer entityId) {
        return ResponseEntity.ok(notificationService.getNotificationTemplates(entityId));
    }
    
    @PostMapping("/templates")
    public ResponseEntity<NotificationMessage> createTemplate(@RequestBody NotificationMessage template) {
        return ResponseEntity.ok(notificationService.createTemplate(template));
    }
    
    @PutMapping("/templates/{id}")
    public ResponseEntity<NotificationMessage> updateTemplate(
            @PathVariable Integer id,
            @RequestBody NotificationMessage template) {
        return ResponseEntity.ok(notificationService.updateTemplate(id, template));
    }
}
