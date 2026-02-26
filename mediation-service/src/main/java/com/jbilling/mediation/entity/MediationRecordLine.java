package com.jbilling.mediation.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "mediation_record_line")
@Data
public class MediationRecordLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "mediation_record_id")
    private Integer mediationRecordId;
    
    @Column(name = "order_line_id")
    private Integer orderLineId;
    
    @Column(name = "event_description", length = 500)
    private String eventDescription;
    
    @Column(name = "amount")
    private java.math.BigDecimal amount;
    
    @Column(name = "quantity")
    private java.math.BigDecimal quantity;
    
    @Column(name = "optlock")
    private Integer optlock = 0;
}
