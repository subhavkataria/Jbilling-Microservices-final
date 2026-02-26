package com.jbilling.mediation.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "mediation_error_record")
@Data
public class MediationErrorRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "mediation_record_id")
    private Integer mediationRecordId;
    
    @Column(name = "mediation_process_id")
    private Integer mediationProcessId;
    
    @Column(name = "error_code", length = 50)
    private String errorCode;
    
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
    @Column(name = "error_timestamp")
    private LocalDateTime errorTimestamp;
    
    @Column(name = "record_data", length = 2000)
    private String recordData;
    
    @Column(name = "optlock")
    private Integer optlock = 0;
}
