package com.jbilling.customer.repository;

import com.jbilling.customer.dto.CustomerSearchCriteria;
import com.jbilling.customer.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepositoryImpl implements CustomerRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Customer> findByCriteria(CustomerSearchCriteria criteria, Pageable pageable) {
        if (criteria == null) {
            return findAll(pageable);
        }
        
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Customer> query = cb.createQuery(Customer.class);
        Root<Customer> customer = query.from(Customer.class);
        Join<Object, Object> user = customer.join("user", JoinType.LEFT);
        Join<Object, Object> contact = user.join("contact", JoinType.LEFT);
        
        List<Predicate> predicates = buildPredicates(cb, customer, user, contact, criteria);
        
        if (!predicates.isEmpty()) {
            query.where(predicates.toArray(new Predicate[0]));
        }
        
        query.select(customer).distinct(true);
        
        // Apply sorting from pageable
        if (pageable.getSort().isSorted()) {
            List<Order> orders = new ArrayList<>();
            pageable.getSort().forEach(order -> {
                if (order.isAscending()) {
                    orders.add(cb.asc(customer.get(order.getProperty())));
                } else {
                    orders.add(cb.desc(customer.get(order.getProperty())));
                }
            });
            query.orderBy(orders);
        } else {
            query.orderBy(cb.desc(customer.get("id")));
        }
        
        TypedQuery<Customer> typedQuery = entityManager.createQuery(query);
        
        // Get total count
        long total = getTotalCount(cb, criteria);
        
        // Apply pagination
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        
        List<Customer> customers = typedQuery.getResultList();
        return new PageImpl<>(customers, pageable, total);
    }
    
    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<Customer> customer, Join<Object, Object> user, Join<Object, Object> contact, CustomerSearchCriteria criteria) {
        List<Predicate> predicates = new ArrayList<>();
        
        if (criteria.getId() != null) {
            predicates.add(cb.equal(customer.get("id"), criteria.getId()));
        }
        
        // Only add user-related predicates if user join is needed
        boolean needsUserJoin = criteria.getUserName() != null || criteria.getUserStatus() != null || criteria.getDeleted() != null;
        
        if (needsUserJoin) {
            if (criteria.getUserName() != null && !criteria.getUserName().isEmpty()) {
                predicates.add(cb.like(cb.lower(user.get("userName")), "%" + criteria.getUserName().toLowerCase() + "%"));
            }
            
            if (criteria.getUserStatus() != null) {
                predicates.add(cb.equal(user.get("statusId"), criteria.getUserStatus()));
            }
            
            if (criteria.getDeleted() != null) {
                predicates.add(cb.equal(user.get("deleted"), criteria.getDeleted()));
            }
        }
        
        // Only add contact-related predicates if contact join is needed
        boolean needsContactJoin = criteria.getCompany() != null || criteria.getFirstName() != null || 
                                   criteria.getLastName() != null || criteria.getOrganizationName() != null ||
                                   criteria.getEmail() != null || criteria.getPhoneNumber() != null || 
                                   criteria.getPostalCode() != null;
        
        if (needsContactJoin) {
            if (criteria.getCompany() != null && !criteria.getCompany().isEmpty()) {
                predicates.add(cb.like(cb.lower(contact.get("organizationName")), "%" + criteria.getCompany().toLowerCase() + "%"));
            }
            
            if (criteria.getFirstName() != null && !criteria.getFirstName().isEmpty()) {
                predicates.add(cb.like(cb.lower(contact.get("firstName")), "%" + criteria.getFirstName().toLowerCase() + "%"));
            }
            
            if (criteria.getLastName() != null && !criteria.getLastName().isEmpty()) {
                predicates.add(cb.like(cb.lower(contact.get("lastName")), "%" + criteria.getLastName().toLowerCase() + "%"));
            }
            
            if (criteria.getOrganizationName() != null && !criteria.getOrganizationName().isEmpty()) {
                predicates.add(cb.like(cb.lower(contact.get("organizationName")), "%" + criteria.getOrganizationName().toLowerCase() + "%"));
            }
            
            if (criteria.getEmail() != null && !criteria.getEmail().isEmpty()) {
                predicates.add(cb.like(cb.lower(contact.get("email")), "%" + criteria.getEmail().toLowerCase() + "%"));
            }
            
            if (criteria.getPhoneNumber() != null && !criteria.getPhoneNumber().isEmpty()) {
                predicates.add(cb.like(contact.get("phoneNumber"), "%" + criteria.getPhoneNumber() + "%"));
            }
            
            if (criteria.getPostalCode() != null && !criteria.getPostalCode().isEmpty()) {
                predicates.add(cb.like(contact.get("postalCode"), "%" + criteria.getPostalCode() + "%"));
            }
        }
        
        if (criteria.getParentId() != null) {
            if (criteria.getParentId() == -1) {
                predicates.add(cb.isNotNull(customer.get("parentId")));
            } else {
                predicates.add(cb.equal(customer.get("parentId"), criteria.getParentId()));
            }
        }
        
        if (criteria.getPartnerId() != null) {
            predicates.add(cb.equal(customer.get("partnerId"), criteria.getPartnerId()));
        }
        
        if (criteria.getIsParent() != null) {
            predicates.add(cb.equal(customer.get("isParent"), criteria.getIsParent()));
        }
        
        return predicates;
    }
    
    private Page<Customer> findAll(Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Customer> query = cb.createQuery(Customer.class);
        Root<Customer> customer = query.from(Customer.class);
        
        query.orderBy(cb.desc(customer.get("id")));
        
        TypedQuery<Customer> typedQuery = entityManager.createQuery(query);
        
        long total = getTotalCountSimple(cb);
        
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        
        List<Customer> customers = typedQuery.getResultList();
        return new PageImpl<>(customers, pageable, total);
    }
    
    private long getTotalCount(CriteriaBuilder cb, CustomerSearchCriteria criteria) {
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Customer> countRoot = countQuery.from(Customer.class);
        Join<Object, Object> countUser = countRoot.join("user", JoinType.LEFT);
        Join<Object, Object> countContact = countUser.join("contact", JoinType.LEFT);
        
        List<Predicate> countPredicates = buildPredicates(cb, countRoot, countUser, countContact, criteria);
        
        countQuery.select(cb.count(countRoot));
        
        if (!countPredicates.isEmpty()) {
            countQuery.where(countPredicates.toArray(new Predicate[0]));
        }
        
        return entityManager.createQuery(countQuery).getSingleResult();
    }
    
    private long getTotalCountSimple(CriteriaBuilder cb) {
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Customer> countRoot = countQuery.from(Customer.class);
        
        countQuery.select(cb.count(countRoot));
        
        return entityManager.createQuery(countQuery).getSingleResult();
    }
}