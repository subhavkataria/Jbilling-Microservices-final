package com.jbilling.notification.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "notification_message_section")
@Data
public class NotificationMessageSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "message_id")
    private Integer messageId;
    
    @Column(name = "section")
    private Integer section;
    
    @Column(name = "optlock")
    private Integer optlock;
}
