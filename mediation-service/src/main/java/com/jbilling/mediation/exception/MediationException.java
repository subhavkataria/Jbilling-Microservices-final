package com.jbilling.mediation.exception;

import lombok.Getter;

@Getter
public class MediationException extends Exception {
    
    private final String errorCode;
    private final String[] recordData;
    
    public MediationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.recordData = null;
    }
    
    public MediationException(String errorCode, String message, String[] recordData) {
        super(message);
        this.errorCode = errorCode;
        this.recordData = recordData;
    }
    
    public MediationException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.recordData = null;
    }
}
