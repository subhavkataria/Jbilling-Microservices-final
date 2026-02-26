package com.jbilling.catalog.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Map;

@Data
public class ProductDTO {
    private Integer id;
    private String internalNumber;
    private Integer entityId;
    private Integer hasDecimals;
    private Boolean percentage;
    private Integer priceManual;
    private String glCode;
    private Boolean standardAvailability;
    private Integer assetManagementEnabled;
    private Boolean global;
    private BigDecimal standardPartnerPercentage;
    private BigDecimal masterPartnerPercentage;
    private Date activeSince;
    private Date activeUntil;
    private Integer reservationDuration;
    private String description;
    private Integer[] categoryIds;
    private Integer[] excludedCategoryIds;
    private List<DependencyDTO> dependencies;
    private Map<String, Object> metaFields;
    private List<PriceDTO> prices;
    private String companyName;
}
