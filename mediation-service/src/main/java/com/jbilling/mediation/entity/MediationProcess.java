package com.jbilling.mediation.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "mediation_process")
@Data
public class MediationProcess {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "configuration_id")
    private Integer configurationId;
    
    @Column(name = "start_datetime")
    private LocalDateTime startDatetime;
    
    @Column(name = "end_datetime")
    private LocalDateTime endDatetime;
    
    @Column(name = "orders_affected")
    private Integer ordersAffected;
    
    @Column(name = "optlock")
    private Integer optlock;
}
