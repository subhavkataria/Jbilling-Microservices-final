package com.jbilling.mediation.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MediationProcessSearchCriteria {
    private Integer id;
    private Integer configurationId;
    private LocalDateTime startDateFrom;
    private LocalDateTime startDateTo;
    private LocalDateTime endDateFrom;
    private LocalDateTime endDateTo;
    private Integer ordersAffectedMin;
    private Integer ordersAffectedMax;
}
