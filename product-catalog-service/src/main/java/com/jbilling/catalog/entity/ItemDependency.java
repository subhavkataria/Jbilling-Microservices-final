package com.jbilling.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "item_dependency")
@Data
public class ItemDependency {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "item_id")
    private Integer itemId;
    
    @Column(name = "dependent_item_id")
    private Integer dependentItemId;
    
    @Column(name = "dependent_item_type_id")
    private Integer dependentItemTypeId;
    
    @Column(name = "min")
    private Integer minimum;
    
    @Column(name = "max")
    private Integer maximum;
    
    @Column(name = "dtype")
    private String dtype;
}
