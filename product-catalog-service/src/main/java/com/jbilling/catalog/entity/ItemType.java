package com.jbilling.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "item_type")
@Data
public class ItemType {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "entity_id")
    private Integer entityId;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "order_line_type_id")
    private Integer orderLineTypeId;
    
    @Column(name = "internal")
    private Boolean internal;
    
    @Column(name = "global")
    private Boolean global;
    
    @Column(name = "allow_asset_management")
    private Integer allowAssetManagement;
    
    @Column(name = "asset_identifier_label")
    private String assetIdentifierLabel;
    
    @Column(name = "one_per_order")
    private Boolean onePerOrder;
    
    @Column(name = "one_per_customer")
    private Boolean onePerCustomer;
    
    @Column(name = "parent_id")
    private Integer parentId;
    
    @ManyToMany(mappedBy = "itemTypes", fetch = FetchType.LAZY)
    private Set<Product> items = new HashSet<>();
    
    @ManyToMany(mappedBy = "excludedTypes", fetch = FetchType.LAZY)
    private Set<Product> excludedItems = new HashSet<>();
    
    @OneToMany(mappedBy = "itemTypeId", fetch = FetchType.LAZY)
    private Set<AssetStatus> assetStatuses = new HashSet<>();
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "item_type_meta_field_map",
        joinColumns = @JoinColumn(name = "item_type_id"),
        inverseJoinColumns = @JoinColumn(name = "meta_field_value_id"))
    private Set<MetaFieldValue> metaFields = new HashSet<>();
}
