package com.jbilling.mediation.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "aws.enabled", havingValue = "true")
@Slf4j
public class CloudWatchMetricsService {
    
    private final Counter cdrProcessedCounter;
    private final Counter cdrErrorCounter;
    private final Timer processingTimer;
    private final MeterRegistry meterRegistry;
    
    public CloudWatchMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.cdrProcessedCounter = Counter.builder("mediation.cdr.processed")
            .description("Number of CDR files processed")
            .register(meterRegistry);
        this.cdrErrorCounter = Counter.builder("mediation.cdr.errors")
            .description("Number of CDR processing errors")
            .register(meterRegistry);
        this.processingTimer = Timer.builder("mediation.processing.duration")
            .description("CDR processing duration")
            .register(meterRegistry);
    }
    
    public void recordCDRProcessed(int recordCount) {
        cdrProcessedCounter.increment();
        meterRegistry.gauge("mediation.cdr.records", recordCount);
        log.debug("Recorded CDR processed metric: {} records", recordCount);
    }
    
    public void recordCDRError() {
        cdrErrorCounter.increment();
        log.debug("Recorded CDR error metric");
    }
    
    public Timer.Sample startTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void stopTimer(Timer.Sample sample) {
        sample.stop(processingTimer);
    }
}
