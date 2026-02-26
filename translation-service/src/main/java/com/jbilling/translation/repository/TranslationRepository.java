package com.jbilling.translation.repository;

import com.jbilling.translation.model.Translation;
import com.jbilling.translation.model.TranslationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TranslationRepository extends JpaRepository<Translation, TranslationId> {
    
    Optional<Translation> findByTableIdAndForeignIdAndPseudoColumnAndLanguageId(
        Integer tableId, Integer foreignId, String pseudoColumn, Integer languageId);
    
    List<Translation> findByTableIdAndForeignIdAndPseudoColumn(
        Integer tableId, Integer foreignId, String pseudoColumn);

        Optional<Translation> findByTableIdAndPseudoColumnAndLanguageId(
        Integer tableId, String pseudoColumn, Integer languageId);
    
    List<Translation> findByTableIdAndPseudoColumn(
        Integer tableId, String pseudoColumn);
}
