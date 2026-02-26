package com.jbilling.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "international_description")
@Data
public class ProductDescription {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "table_id")
    private Integer tableId;
    
    @Column(name = "foreign_id")
    private Integer foreignId;
    
    @Column(name = "psudo_column")
    private String psudoColumn;
    
    @Column(name = "language_id")
    private Integer languageId;
    
    @Column(name = "content")
    private String content;
}
