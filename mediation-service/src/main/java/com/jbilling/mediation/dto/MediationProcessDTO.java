package com.jbilling.mediation.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MediationProcessDTO {
    private Integer id;
    private Integer configurationId;
    private String configurationName;
    private LocalDateTime startDatetime;
    private LocalDateTime endDatetime;
    private Integer ordersAffected;
    private Integer recordsProcessed;
    private List<MediationRecordDTO> records;
}
