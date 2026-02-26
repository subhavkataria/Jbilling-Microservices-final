package com.jbilling.catalog.repository;

import com.jbilling.catalog.entity.ItemPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ItemPriceRepository extends JpaRepository<ItemPrice, Integer> {
    
    @Query("SELECT ip FROM ItemPrice ip WHERE ip.itemId = ?1")
    List<ItemPrice> findByItemId(Integer itemId);
    
    @Query("SELECT ip FROM ItemPrice ip WHERE ip.itemId = ?1 AND ip.currencyId = ?2")
    List<ItemPrice> findByItemIdAndCurrencyId(Integer itemId, Integer currencyId);
}
