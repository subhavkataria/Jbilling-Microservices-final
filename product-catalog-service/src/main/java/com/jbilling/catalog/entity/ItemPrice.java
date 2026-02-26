package com.jbilling.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Date;

@Entity
@Table(name = "item_price")
@Data
public class ItemPrice {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "item_id")
    private Integer itemId;
    
    @Column(name = "currency_id")
    private Integer currencyId;
    
    @Column(name = "price")
    private BigDecimal price;
    
    @Column(name = "optlock")
    private Integer optlock;

    @Column(name = "start_date")
    private Date startDate;
}
