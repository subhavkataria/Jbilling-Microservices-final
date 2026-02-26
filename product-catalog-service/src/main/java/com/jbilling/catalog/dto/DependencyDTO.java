package com.jbilling.catalog.dto;

import lombok.Data;

@Data
public class DependencyDTO {
    private Integer id;
    private Integer dependentItemId;
    private Integer dependentItemTypeId;
    private Integer minimum;
    private Integer maximum;
    private String  dtype;
}
