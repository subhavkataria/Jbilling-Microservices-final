package com.jbilling.catalog.dto;

import lombok.Data;

@Data
public class ProductSearchDTO {
    private String description;
    private String internalNumber;
    private String glCode;
    private Integer hasDecimals;
    private Integer categoryId;
    private Integer entityId;
}
