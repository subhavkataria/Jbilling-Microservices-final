package com.jbilling.catalog.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PriceDTO {
    private Integer id;
    private Integer currencyId;
    private BigDecimal price;
    private Integer precedence;
}
