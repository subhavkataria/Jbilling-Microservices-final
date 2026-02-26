package com.jbilling.customer.repository;

import com.jbilling.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer>, CustomerRepositoryCustom {
    Optional<Customer> findByUserId(Integer userId);
    List<Customer> findByParentId(Integer parentId);
    List<Customer> findByPartnerId(Integer partnerId);
    
    @Query("SELECT c FROM Customer c WHERE c.excludeAging = 0")
    List<Customer> findCustomersForAging();
}
