package com.jbilling.notification.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "notification_message")
@Data
public class NotificationMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "type_id")
    private Integer typeId;
    
    @Column(name = "entity_id", nullable = false)
    private Integer entityId;
    
    @Column(name = "language_id", nullable = false)
    private Integer languageId;
    
    @Column(name = "use_flag", nullable = false)
    private Integer useFlag = 1;
    
    @Column(name = "optlock", nullable = false)
    private Integer optlock = 0;
}
