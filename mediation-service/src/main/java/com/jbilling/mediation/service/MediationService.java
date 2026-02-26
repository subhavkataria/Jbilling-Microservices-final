package com.jbilling.mediation.service;

import com.jbilling.mediation.constants.MediationRecordStatus;
import com.jbilling.mediation.dto.MediationProcessDTO;
import com.jbilling.mediation.dto.MediationProcessSearchCriteria;
import com.jbilling.mediation.dto.MediationProcessingResult;
import com.jbilling.mediation.dto.MediationRecordDTO;
import com.jbilling.mediation.entity.MediationConfiguration;
import com.jbilling.mediation.entity.MediationErrorRecord;
import com.jbilling.mediation.entity.MediationProcess;
import com.jbilling.mediation.entity.MediationRecord;
import com.jbilling.mediation.plugin.IMediationProcessor;
import com.jbilling.mediation.plugin.IMediationReader;
import com.jbilling.mediation.plugin.MediationPluginRegistry;
import com.jbilling.mediation.repository.MediationConfigurationRepository;
import com.jbilling.mediation.repository.MediationErrorRecordRepository;
import com.jbilling.mediation.repository.MediationProcessRepository;
import com.jbilling.mediation.repository.MediationRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MediationService {
    
    private final MediationConfigurationRepository configRepository;
    private final MediationProcessRepository processRepository;
    private final MediationRecordRepository recordRepository;
    private final MediationPluginRegistry pluginRegistry;
    private final MediationErrorRecordRepository errorRecordRepository;
    
    @Transactional(readOnly = true)
    public Page<MediationProcessDTO> searchProcesses(MediationProcessSearchCriteria criteria, Pageable pageable) {
        return processRepository.findByCriteria(criteria, pageable)
            .map(p -> {
                MediationConfiguration config = configRepository.findById(p.getConfigurationId())
                    .orElse(null);
                return mapToDTO(p, config);
            });
    }
    
    @Transactional(readOnly = true)
    public Page<MediationProcessDTO> getAllProcesses(Pageable pageable) {
        try {
            return processRepository.findAll(pageable)
                .map(p -> {
                    MediationConfiguration config = null;
                    try {
                        config = configRepository.findById(p.getConfigurationId()).orElse(null);
                    } catch (Exception e) {
                        // Ignore config lookup errors
                    }
                    return mapToDTO(p, config);
                });
        } catch (Exception e) {
            log.error("Error fetching processes: {}", e.getMessage());
            // Return empty page if database is not available
            return Page.empty(pageable);
        }
    }
    
    @Transactional
    public MediationProcessDTO processCDRFile(Integer configId, MultipartFile file) {
        MediationConfiguration config = configRepository.findById(configId)
            .orElseThrow(() -> new RuntimeException("Configuration not found"));
        
        MediationProcess process = new MediationProcess();
        process.setConfigurationId(configId);
        process.setStartDatetime(LocalDateTime.now());
        process.setOrdersAffected(0);
        process = processRepository.save(process);
        
        IMediationReader reader = null;
        IMediationProcessor processor = null;
        int recordCount = 0;
        
        try {
            // Get plugins from registry
            reader = pluginRegistry.getReader(config.getReaderPlugin());
            processor = pluginRegistry.getProcessor(config.getProcessorPlugin());
            
            log.info("Using reader: {} and processor: {}", reader.getName(), processor.getName());
            
            // Initialize
            reader.open(file.getInputStream());
            processor.initialize(config);
            
            // Process each record
            int errorCount = 0;
            while (reader.hasNext()) {
                String[] data = reader.next();
                
                MediationRecord record = new MediationRecord();
                record.setIdKey(data[0]);
                record.setStartDatetime(LocalDateTime.now());
                record.setMediationProcessId(process.getId());
                recordRepository.save(record);
                
                try {
                    // Process with plugin
                    MediationProcessingResult result = processor.process(record, data, config);
                    
                    if (result.isSuccess()) {
                        record.setStatusId(MediationRecordStatus.STATUS_PROCESSED);
                    } else {
                        record.setStatusId(MediationRecordStatus.STATUS_ERROR);
                        record.setErrorCode(result.getErrorCode());
                        record.setErrorMessage(result.getErrorMessage());
                        
                        // Create detailed error record
                        MediationErrorRecord errorRecord = new MediationErrorRecord();
                        errorRecord.setMediationRecordId(record.getId());
                        errorRecord.setMediationProcessId(process.getId());
                        errorRecord.setErrorCode(result.getErrorCode());
                        errorRecord.setErrorMessage(result.getErrorMessage());
                        errorRecord.setErrorTimestamp(LocalDateTime.now());
                        errorRecord.setRecordData(String.join(",", data));
                        errorRecordRepository.save(errorRecord);
                        
                        errorCount++;
                    }
                    
                    recordRepository.save(record);
                    
                } catch (Exception e) {
                    record.setStatusId(MediationRecordStatus.STATUS_ERROR);
                    record.setErrorCode("ERR_UNKNOWN");
                    record.setErrorMessage(e.getMessage());
                    recordRepository.save(record);
                    errorCount++;
                    log.error("Error processing record: {}", data[0], e);
                }
                
                recordCount++;
            }
            
            log.info("Processed {} records, {} errors", recordCount, errorCount);
        } catch (Exception e) {
            log.error("Error processing CDR file", e);
            throw new RuntimeException("Failed to process CDR file", e);
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception e) { log.error("Error closing reader", e); }
            }
        }
        
        process.setEndDatetime(LocalDateTime.now());
        process.setOrdersAffected(recordCount);
        processRepository.save(process);
        
        return mapToDTO(process, config);
    }
    
    @Transactional(readOnly = true)
    public List<MediationProcessDTO> getProcessHistory(Integer configId) {
        return processRepository.findByConfigurationIdOrderByStartDatetimeDesc(configId)
            .stream()
            .map(p -> {
                MediationConfiguration config = configRepository.findById(p.getConfigurationId()).orElseThrow();
                return mapToDTO(p, config);
            })
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public MediationProcessDTO getProcessDetails(Integer processId) {
        MediationProcess process = processRepository.findById(processId)
            .orElseThrow(() -> new RuntimeException("Process not found"));
        MediationConfiguration config = configRepository.findById(process.getConfigurationId()).orElseThrow();
        
        MediationProcessDTO dto = mapToDTO(process, config);
        List<MediationRecordDTO> records = recordRepository.findByMediationProcessId(processId)
            .stream()
            .map(this::mapRecordToDTO)
            .collect(Collectors.toList());
        dto.setRecords(records);
        dto.setRecordsProcessed(records.size());
        
        return dto;
    }
    
    @Transactional
    public void createConfiguration(String name, Integer entityId) {
        MediationConfiguration config = new MediationConfiguration();
        config.setName(name);
        config.setEntityId(entityId);
        config.setCreateDatetime(LocalDateTime.now());
        configRepository.save(config);
    }
    
    @Transactional(readOnly = true)
    public List<MediationConfiguration> getAllConfigurations(Integer entityId) {
        return configRepository.findByEntityIdOrderByOrderValue(entityId);
    }
    
    private MediationProcessDTO mapToDTO(MediationProcess process, MediationConfiguration config) {
        MediationProcessDTO dto = new MediationProcessDTO();
        dto.setId(process.getId());
        dto.setConfigurationId(process.getConfigurationId());
        dto.setConfigurationName(config != null ? config.getName() : "Unknown");
        dto.setStartDatetime(process.getStartDatetime());
        dto.setEndDatetime(process.getEndDatetime());
        dto.setOrdersAffected(process.getOrdersAffected());
        return dto;
    }
    
    private MediationRecordDTO mapRecordToDTO(MediationRecord record) {
        MediationRecordDTO dto = new MediationRecordDTO();
        dto.setId(record.getId());
        dto.setIdKey(record.getIdKey());
        dto.setStartDatetime(record.getStartDatetime());
        dto.setStatusId(record.getStatusId());
        dto.setStatusDescription(record.getStatusId() == 1 ? "Processed" : "Error");
        return dto;
    }
}
