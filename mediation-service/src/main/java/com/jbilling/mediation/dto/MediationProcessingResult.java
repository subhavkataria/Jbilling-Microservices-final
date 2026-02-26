package com.jbilling.mediation.dto;

import lombok.Data;

@Data
public class MediationProcessingResult {
    
    private boolean success;
    private String errorCode;
    private String errorMessage;
    private Integer recordLineId;
    private java.math.BigDecimal amount;
    
    public static MediationProcessingResult success(Integer recordLineId, java.math.BigDecimal amount) {
        MediationProcessingResult result = new MediationProcessingResult();
        result.setSuccess(true);
        result.setRecordLineId(recordLineId);
        result.setAmount(amount);
        return result;
    }
    
    public static MediationProcessingResult error(String errorCode, String errorMessage) {
        MediationProcessingResult result = new MediationProcessingResult();
        result.setSuccess(false);
        result.setErrorCode(errorCode);
        result.setErrorMessage(errorMessage);
        return result;
    }
}
