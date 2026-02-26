package com.jbilling.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "asset_status")
@Data
public class AssetStatus {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "item_type_id")
    private Integer itemTypeId;
    
    @Column(name = "is_default")
    private Integer isDefault;
    
    @Column(name = "is_available")
    private Integer isAvailable;
    
    @Column(name = "is_order_saved")
    private Integer isOrderSaved;
    
    @Column(name = "deleted")
    private Integer deleted;
}
