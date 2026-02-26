package com.jbilling.mediation.plugin.processor;

import com.jbilling.mediation.dto.MediationProcessingResult;
import com.jbilling.mediation.entity.MediationConfiguration;
import com.jbilling.mediation.entity.MediationRecord;
import com.jbilling.mediation.plugin.IMediationProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component("defaultProcessor")
@Slf4j
public class DefaultMediationProcessor implements IMediationProcessor {
    
    @Override
    public void initialize(MediationConfiguration config) throws Exception {
        log.info("Default processor initialized for config: {}", config.getName());
    }
    
    @Override
    public MediationProcessingResult process(MediationRecord record, String[] data, MediationConfiguration config) throws Exception {
        log.debug("Processing record: {}", record.getIdKey());
        return MediationProcessingResult.success(null, null);
    }
    
    @Override
    public String getName() {
        return "Default Processor";
    }
}
