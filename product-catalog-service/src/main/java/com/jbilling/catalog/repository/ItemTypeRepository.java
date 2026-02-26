package com.jbilling.catalog.repository;

import com.jbilling.catalog.entity.ItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ItemTypeRepository extends JpaRepository<ItemType, Integer> {
    
    @Query("SELECT it FROM ItemType it WHERE it.entityId = ?1 OR it.global = false")
    List<ItemType> findByEntityIdOrGlobal(Integer entityId);
    
    @Query("SELECT it FROM ItemType it WHERE it.parentId = ?1")
    List<ItemType> findByParentId(Integer parentId);
    
    @Query("SELECT it FROM ItemType it WHERE it.parentId IS NULL AND (it.entityId = ?1 OR it.global = false)")
    List<ItemType> findRootCategories(Integer entityId);
}
