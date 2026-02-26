package com.jbilling.mediation.plugin.processor;

import com.jbilling.mediation.constants.MediationErrorCode;
import com.jbilling.mediation.dto.MediationProcessingResult;
import com.jbilling.mediation.entity.MediationConfiguration;
import com.jbilling.mediation.entity.MediationRecord;
import com.jbilling.mediation.entity.MediationRecordLine;
import com.jbilling.mediation.plugin.IMediationProcessor;
import com.jbilling.mediation.repository.MediationRecordLineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component("telecomProcessor")
@Slf4j
@RequiredArgsConstructor
public class TelecomMediationProcessor implements IMediationProcessor {
    
    private final MediationRecordLineRepository recordLineRepository;
    private DateTimeFormatter dateFormatter;
    
    @Override
    public void initialize(MediationConfiguration config) throws Exception {
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        log.info("Telecom processor initialized for config: {}", config.getName());
    }
    
    @Override
    public MediationProcessingResult process(MediationRecord record, String[] data, MediationConfiguration config) throws Exception {
        try {
            if (data.length < 5) {
                return MediationProcessingResult.error(
                    MediationErrorCode.ERR_MISSING_FIELD,
                    "Invalid CDR format, expected 5 fields, got " + data.length
                );
            }
            
            String phoneNumber = data[1];
            int duration = Integer.parseInt(data[2]);
            LocalDateTime callDate = LocalDateTime.parse(data[3], dateFormatter);
            String destination = data[4];
            
            BigDecimal amount = calculateCharge(duration);
            
            MediationRecordLine recordLine = new MediationRecordLine();
            recordLine.setMediationRecordId(record.getId());
            recordLine.setEventDescription("Call to " + destination + " for " + duration + " seconds");
            recordLine.setAmount(amount);
            recordLine.setQuantity(BigDecimal.valueOf(duration));
            recordLineRepository.save(recordLine);
            
            log.debug("Processed telecom CDR: phone={}, duration={}, amount={}", 
                      phoneNumber, duration, amount);
            
            return MediationProcessingResult.success(recordLine.getId(), amount);
            
        } catch (NumberFormatException e) {
            return MediationProcessingResult.error(
                MediationErrorCode.ERR_INVALID_DATA,
                "Invalid number format: " + e.getMessage()
            );
        } catch (Exception e) {
            return MediationProcessingResult.error(
                MediationErrorCode.ERR_UNKNOWN,
                "Processing failed: " + e.getMessage()
            );
        }
    }
    
    private BigDecimal calculateCharge(int duration) {
        return BigDecimal.valueOf(duration * 0.05);
    }
    
    @Override
    public String getName() {
        return "Telecom Processor";
    }
}
