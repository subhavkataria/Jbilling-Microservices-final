package com.jbilling.catalog.repository;

import com.jbilling.catalog.entity.AssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface AssetStatusRepository extends JpaRepository<AssetStatus, Integer> {
    
    List<AssetStatus> findByItemTypeId(Integer itemTypeId);
    
    @Query("SELECT a FROM AssetStatus a WHERE a.itemTypeId = ?1 AND a.deleted = 0")
    List<AssetStatus> findActiveByItemTypeId(Integer itemTypeId);
    
    @Query("SELECT a FROM AssetStatus a WHERE a.itemTypeId = ?1 AND a.isDefault = 1 AND a.deleted = 0")
    Optional<AssetStatus> findDefaultByItemTypeId(Integer itemTypeId);
}
