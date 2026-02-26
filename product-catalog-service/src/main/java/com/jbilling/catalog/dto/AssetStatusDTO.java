package com.jbilling.catalog.dto;

import lombok.Data;

@Data
public class AssetStatusDTO {
    private Integer id;
    private Integer itemTypeId;
    private Integer isDefault;
    private Integer isAvailable;
    private Integer isOrderSaved;
}
