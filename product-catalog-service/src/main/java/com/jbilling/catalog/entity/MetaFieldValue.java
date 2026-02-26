package com.jbilling.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "meta_field_value")
@Data
public class MetaFieldValue {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "meta_field_name_id")
    private Integer metaFieldNameId;
    
    @Column(name = "string_value")
    private String stringValue;
    
    @Column(name = "integer_value")
    private Integer integerValue;
    
    @Column(name = "decimal_value")
    private java.math.BigDecimal decimalValue;
    
    @Column(name = "date_value")
    private java.sql.Date dateValue;
    
    @Column(name = "boolean_value")
    private Integer booleanValue;
}
