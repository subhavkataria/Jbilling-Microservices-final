package com.jbilling.catalog.repository;

import com.jbilling.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    
    @Query("SELECT p FROM Product p WHERE p.deleted = 0")
    List<Product> findAllActive();
    
    @Query("SELECT p FROM Product p WHERE p.deleted = 0 AND p.id = ?1")
    Optional<Product> findActiveById(Integer id);
    
    @Query("SELECT p FROM Product p WHERE p.deleted = 0 AND p.entityId = ?1")
    List<Product> findByEntityId(Integer entityId);
    
    @Query("SELECT p FROM Product p WHERE p.deleted = 0 AND p.internalNumber = ?1")
    Optional<Product> findByInternalNumber(String internalNumber);
    
    @Query("SELECT p FROM Product p WHERE p.deleted = 0 AND p.global = true")
    List<Product> findGlobalProducts();
    
    @Query("SELECT p FROM Product p WHERE p.deleted = 0 AND (p.entityId = ?1 OR p.global = true)")
    List<Product> findByEntityIdOrGlobal(Integer entityId);
    
    @Query("SELECT p FROM Product p JOIN p.itemTypes t WHERE p.deleted = 0 AND t.id = :typeId")
    List<Product> findByTypeId(@Param("typeId") Integer typeId);
    
    @Query("SELECT p FROM Product p WHERE p.deleted = 0 AND p.assetManagementEnabled = 1")
    List<Product> findWithAssetManagement();
    
    @Query("SELECT p FROM Product p WHERE p.deleted = 0 AND (p.internalNumber LIKE %:search% OR p.glCode LIKE %:search%)")
    List<Product> searchProducts(@Param("search") String search);
}
