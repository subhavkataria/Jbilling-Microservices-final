package com.jbilling.mediation.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "mediation_cfg")
@Data
public class MediationConfiguration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "entity_id")
    private Integer entityId;
    
    @Column(name = "pluggable_task_id")
    private Integer pluggableTaskId;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "order_value")
    private Integer orderValue;
    
    @Column(name = "create_datetime")
    private LocalDateTime createDatetime;
    
    @Column(name = "optlock")
    private Integer optlock = 0;
    
    // Plugin configuration
    @Column(name = "reader_plugin")
    private String readerPlugin = "csvReader";
    
    @Column(name = "processor_plugin")
    private String processorPlugin = "defaultProcessor";
}
