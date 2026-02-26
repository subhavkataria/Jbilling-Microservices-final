package com.jbilling.notification.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "notification_message_line")
@Data
public class NotificationMessageLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "message_section_id")
    private Integer messageSectionId;
    
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "optlock")
    private Integer optlock;
}
