package com.jbilling.customer.repository;

import com.jbilling.customer.dto.CustomerSearchCriteria;
import com.jbilling.customer.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerRepositoryCustom {
    Page<Customer> findByCriteria(CustomerSearchCriteria criteria, Pageable pageable);
}