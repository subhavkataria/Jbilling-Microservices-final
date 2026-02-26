package com.jbilling.translation.model;

import lombok.*;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TranslationId implements Serializable {
    private Integer tableId;
    private Integer foreignId;
    private String pseudoColumn;
    private Integer languageId;
}
