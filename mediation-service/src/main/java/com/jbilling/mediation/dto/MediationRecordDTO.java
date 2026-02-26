package com.jbilling.mediation.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class MediationRecordDTO {
    private Integer id;
    private String idKey;
    private LocalDateTime startDatetime;
    private Integer statusId;
    private String statusDescription;
    private Map<String, String> recordData;
}
