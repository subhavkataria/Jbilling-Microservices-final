package com.jbilling.mediation.controller;

import com.jbilling.mediation.dto.MediationProcessDTO;
import com.jbilling.mediation.dto.MediationProcessSearchCriteria;
import com.jbilling.mediation.entity.MediationConfiguration;
import com.jbilling.mediation.service.MediationService;
import com.jbilling.mediation.service.AwsMediationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/mediation")
@RequiredArgsConstructor
public class MediationController {
    
    private final MediationService mediationService;
    
    @Autowired(required = false)
    private AwsMediationService awsMediationService;
    
    @Value("${aws.enabled:false}")
    private boolean awsEnabled;
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Mediation Service is running");
    }
    
    @PostMapping("/processes/search")
    public ResponseEntity<Page<MediationProcessDTO>> searchProcesses(
            @RequestBody MediationProcessSearchCriteria criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(required = false) String order) {
        
        // Handle sort parameter in format "field,direction" or separate order parameter
        String sortField = sort;
        Sort.Direction direction = Sort.Direction.DESC;
        
        if (sort.contains(",")) {
            String[] parts = sort.split(",");
            sortField = parts[0];
            direction = "asc".equalsIgnoreCase(parts[1]) ? Sort.Direction.ASC : Sort.Direction.DESC;
        } else if (order != null) {
            direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
        return ResponseEntity.ok(mediationService.searchProcesses(criteria, pageable));
    }
    
    @GetMapping("/processes")
    public ResponseEntity<Page<MediationProcessDTO>> getAllProcesses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(required = false) String order) {
        
        // Handle sort parameter in format "field,direction" or separate order parameter
        String sortField = sort;
        Sort.Direction direction = Sort.Direction.DESC;
        
        if (sort.contains(",")) {
            String[] parts = sort.split(",");
            sortField = parts[0];
            direction = "asc".equalsIgnoreCase(parts[1]) ? Sort.Direction.ASC : Sort.Direction.DESC;
        } else if (order != null) {
            direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
        return ResponseEntity.ok(mediationService.getAllProcesses(pageable));
    }
    
    @PostMapping("/process/{configId}")
    public ResponseEntity<MediationProcessDTO> processCDR(
            @PathVariable Integer configId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(mediationService.processCDRFile(configId, file));
    }
    
    @PostMapping("/process/aws/{configId}")
    public ResponseEntity<String> processCDRAws(
            @PathVariable Integer configId,
            @RequestParam("file") MultipartFile file) {
        if (!awsEnabled || awsMediationService == null) {
            return ResponseEntity.badRequest().body("AWS integration not enabled");
        }
        return ResponseEntity.ok(awsMediationService.processCDRFileAsync(configId, file));
    }
    
    @GetMapping("/process/history/{configId}")
    public ResponseEntity<List<MediationProcessDTO>> getProcessHistory(@PathVariable Integer configId) {
        return ResponseEntity.ok(mediationService.getProcessHistory(configId));
    }
    
    @GetMapping("/process/{processId}")
    public ResponseEntity<MediationProcessDTO> getProcessDetails(@PathVariable Integer processId) {
        return ResponseEntity.ok(mediationService.getProcessDetails(processId));
    }
    
    @PostMapping("/configuration")
    public ResponseEntity<Void> createConfiguration(
            @RequestParam String name,
            @RequestParam Integer entityId) {
        mediationService.createConfiguration(name, entityId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/configuration/{entityId}")
    public ResponseEntity<List<MediationConfiguration>> getConfigurations(@PathVariable Integer entityId) {
        return ResponseEntity.ok(mediationService.getAllConfigurations(entityId));
    }
}
