package com.jbilling.mediation.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "mediation_record")
@Data
public class MediationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "id_key")
    private String idKey;
    
    @Column(name = "start_datetime")
    private LocalDateTime startDatetime;
    
    @Column(name = "mediation_process_id")
    private Integer mediationProcessId;
    
    @Column(name = "status_id")
    private Integer statusId;
    
    @Column(name = "error_code", length = 50)
    private String errorCode;
    
    @Column(name = "error_message", length = 500)
    private String errorMessage;
    
    @Column(name = "optlock")
    private Integer optlock;
}
