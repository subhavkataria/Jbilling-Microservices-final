package com.jbilling.catalog.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.sql.Date;

@Data
public class ProductResponseDTO {
    private Integer id;
    private String internalNumber;
    private String description;
    private Integer entityId;
    private Integer  hasDecimals;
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
    private String companyName;
}
