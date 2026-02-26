package com.jbilling.mediation.plugin;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class MediationPluginRegistry {
    
    private final ApplicationContext applicationContext;
    private final Map<String, Class<? extends IMediationReader>> readerRegistry = new HashMap<>();
    private final Map<String, Class<? extends IMediationProcessor>> processorRegistry = new HashMap<>();
    
    public void registerReader(String name, Class<? extends IMediationReader> readerClass) {
        readerRegistry.put(name, readerClass);
        log.info("Registered reader plugin: {}", name);
    }
    
    public void registerProcessor(String name, Class<? extends IMediationProcessor> processorClass) {
        processorRegistry.put(name, processorClass);
        log.info("Registered processor plugin: {}", name);
    }
    
    public IMediationReader getReader(String name) {
        if (name == null || name.isEmpty()) {
            name = "csvReader";
        }
        try {
            return (IMediationReader) applicationContext.getBean(name);
        } catch (Exception e) {
            log.error("Failed to get reader: {}", name, e);
            return applicationContext.getBean("csvReader", IMediationReader.class);
        }
    }
    
    public IMediationProcessor getProcessor(String name) {
        if (name == null || name.isEmpty()) {
            name = "defaultProcessor";
        }
        try {
            return (IMediationProcessor) applicationContext.getBean(name);
        } catch (Exception e) {
            log.error("Failed to get processor: {}", name, e);
            return applicationContext.getBean("defaultProcessor", IMediationProcessor.class);
        }
    }
}
