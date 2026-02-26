package com.jbilling.translation.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "international_description")
@IdClass(TranslationId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Translation {
    
    @Id
    @Column(name = "table_id")
    private Integer tableId;
    
    @Id
    @Column(name = "foreign_id")
    private Integer foreignId;
    
    @Id
    @Column(name = "psudo_column")
    private String pseudoColumn;
    
    @Id
    @Column(name = "language_id")
    private Integer languageId;
    
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
}
