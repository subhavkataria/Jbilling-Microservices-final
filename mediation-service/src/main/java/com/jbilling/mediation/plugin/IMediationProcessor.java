package com.jbilling.mediation.plugin;

import com.jbilling.mediation.dto.MediationProcessingResult;
import com.jbilling.mediation.entity.MediationConfiguration;
import com.jbilling.mediation.entity.MediationRecord;

/**
 * Interface for mediation record processors (like legacy IMediationProcessor)
 */
public interface IMediationProcessor {
    
    /**
     * Process a single mediation record
     * @param record The raw CDR record
     * @param data The parsed data fields
     * @param config The mediation configuration
     * @return Processing result with success/error details
     */
    MediationProcessingResult process(MediationRecord record, String[] data, MediationConfiguration config) throws Exception;
    
    /**
     * Get processor name/type
     */
    String getName();
    
    /**
     * Initialize processor with configuration
     */
    void initialize(MediationConfiguration config) throws Exception;
}
