package com.jbilling.translation.service;

import com.jbilling.translation.model.Translation;
import com.jbilling.translation.repository.TranslationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TranslationService {
    
    private static final Integer ENGLISH_LANGUAGE_ID = 1;
    private final TranslationRepository repository;
    
    //@Cacheable(value = "translations", key = "#tableId + '-' + #foreignId + '-' + #column + '-' + #languageId")
    public String getTranslation(Integer tableId, Integer foreignId, String column, Integer languageId) {
        return repository.findByTableIdAndForeignIdAndPseudoColumnAndLanguageId(
                tableId, foreignId, column, languageId)
            .map(Translation::getContent)
            .orElseGet(() -> languageId.equals(ENGLISH_LANGUAGE_ID) ? null : 
                getTranslation(tableId, foreignId, column, ENGLISH_LANGUAGE_ID));
    }
    
    public Map<Integer, String> getAllTranslations(Integer tableId, Integer foreignId, String column) {
        List<Translation> translations = repository.findAll();
        Map<Integer, String> result = new HashMap<>();
        translations.forEach(t -> result.put(t.getLanguageId(), t.getContent()));
        return result;
    }
    
    public void saveTranslation(Integer tableId, Integer foreignId, String column, 
                                Integer languageId, String content) {
        Translation translation = new Translation(tableId, foreignId, column, languageId, content);
        repository.save(translation);
    }
}
