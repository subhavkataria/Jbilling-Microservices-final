package com.jbilling.translation.controller;

import com.jbilling.translation.service.TranslationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/translations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TranslationController {
    
    private final TranslationService translationService;
    
    @GetMapping
    public ResponseEntity<Map<String, String>> getTranslation(
            @RequestParam(required = false) Integer tableId,
            @RequestParam(required = false) Integer foreignId,
            @RequestParam(required = false) String column,
            @RequestParam(required = false) Integer languageId) {
        if (tableId == null || foreignId == null || column == null || languageId == null) {
            return ResponseEntity.ok(Map.of("translation", ""));
        }
        String translation = translationService.getTranslation(tableId, foreignId, column, languageId);
        return ResponseEntity.ok(Map.of("translation", translation != null ? translation : ""));
    }
    
    @GetMapping("/all")
    public ResponseEntity<Map<Integer, String>> getAllTranslations(
            @RequestParam(required = false) Integer tableId,
            @RequestParam(required = false) Integer foreignId,
            @RequestParam(required = false) String column) {
        return ResponseEntity.ok(translationService.getAllTranslations(tableId, foreignId, column));
    }
    
    @PostMapping
    public ResponseEntity<Void> saveTranslation(@RequestBody TranslationRequest request) {
        translationService.saveTranslation(request.tableId, request.foreignId, 
            request.column, request.languageId, request.content);
        return ResponseEntity.ok().build();
    }
    
    record TranslationRequest(Integer tableId, Integer foreignId, String column, 
                             Integer languageId, String content) {}
}
