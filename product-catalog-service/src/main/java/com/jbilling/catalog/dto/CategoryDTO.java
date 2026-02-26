package com.jbilling.catalog.dto;

import lombok.Data;

@Data
public class CategoryDTO {
    private Integer id;
    private Integer entityId;
    private String description;
    private Integer orderLineTypeId;
    private Boolean internal;
    private Boolean global;
    private Integer allowAssetManagement;
    private String assetIdentifierLabel;
    private Boolean onePerOrder;
    private Boolean onePerCustomer;
    private Integer parentId;
}
