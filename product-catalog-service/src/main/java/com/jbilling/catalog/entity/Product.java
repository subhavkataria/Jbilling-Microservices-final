package com.jbilling.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.SQLRestriction;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "item")
@Data
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "internal_number")
    private String internalNumber;
    
    @Column(name = "entity_id")
    private Integer entityId;
    
    @Column(name = "deleted")
    private Integer deleted = 0;

    @Column(name = "optlock")
    private Integer optlock;
    
    @Column(name = "has_decimals")
    private Integer hasDecimals;
    
    @Column(name = "percentage")
    private Boolean percentage;
    
    @Column(name = "price_manual")
    private Integer priceManual;
    
    @Column(name = "gl_code")
    private String glCode;
    
    @Column(name = "standard_availability")
    private Boolean standardAvailability;
    
    @Column(name = "asset_management_enabled")
    private Integer assetManagementEnabled;
    
    @Column(name = "global")
    private Boolean global;
    
    @Column(name = "standard_partner_percentage")
    private BigDecimal standardPartnerPercentage;
    
    @Column(name = "master_partner_percentage")
    private BigDecimal masterPartnerPercentage;
    
    @Column(name = "active_since")
    private java.sql.Date activeSince;
    
    @Column(name = "active_until")
    private java.sql.Date activeUntil;
    
    @Column(name = "reservation_duration")
    private Integer reservationDuration;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "item_type_map",
        joinColumns = @JoinColumn(name = "item_id"),
        inverseJoinColumns = @JoinColumn(name = "type_id"))
    private Set<ItemType> itemTypes = new HashSet<>();
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "item_type_exclude_map",
        joinColumns = @JoinColumn(name = "item_id"),
        inverseJoinColumns = @JoinColumn(name = "type_id"))
    private Set<ItemType> excludedTypes = new HashSet<>();
    
    @OneToMany(mappedBy = "itemId", fetch = FetchType.LAZY)
    private Set<ItemDependency> dependencies = new HashSet<>();
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "item_meta_field_map",
        joinColumns = @JoinColumn(name = "item_id"),
        inverseJoinColumns = @JoinColumn(name = "meta_field_value_id"))
    private Set<MetaFieldValue> metaFields = new HashSet<>();
    
    @Transient
    public String getDescription() {
        return internalNumber;
    }
}
