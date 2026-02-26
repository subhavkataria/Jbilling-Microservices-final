package com.jbilling.catalog.repository;

import com.jbilling.catalog.entity.ItemDependency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ItemDependencyRepository extends JpaRepository<ItemDependency, Integer> {
    
    List<ItemDependency> findByItemId(Integer itemId);
    
    @Query("SELECT d FROM ItemDependency d WHERE d.itemId = ?1 AND d.dtype = ?2")
    List<ItemDependency> findByItemIdAndType(Integer itemId, Integer dtype);
    
    void deleteByItemId(Integer itemId);
}
