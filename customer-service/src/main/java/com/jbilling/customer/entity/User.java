package com.jbilling.customer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "base_user")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "entity_id")
    private Integer entityId;
    
    @Column(name = "password")
    private String password;
    
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;
    
    @Column(name = "language_id")
    private Integer languageId;
    
    @Column(name = "status_id")
    private Integer statusId;
    
    @Column(name = "subscriber_status")
    private Integer subscriberStatus = 1;
    
    @Column(name = "currency_id")
    private Integer currencyId;
    
    @Column(name = "create_datetime", nullable = false)
    private LocalDateTime createDatetime;
    
    @Column(name = "last_status_change")
    private LocalDateTime lastStatusChange;
    
    @Column(name = "last_login")
    private LocalDateTime lastLogin;
    
    @Column(name = "user_name")
    private String userName;
    
    @Column(name = "failed_attempts", nullable = false)
    private Integer failedAttempts = 0;
    
    @Column(name = "optlock", nullable = false)
    private Integer optlock = 0;
    
    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private Contact contact;
}
