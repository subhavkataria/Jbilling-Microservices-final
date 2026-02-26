package com.jbilling.mediation.repository;

import com.jbilling.mediation.dto.MediationProcessSearchCriteria;
import com.jbilling.mediation.entity.MediationProcess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class MediationProcessRepositoryImpl implements MediationProcessRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<MediationProcess> findByCriteria(MediationProcessSearchCriteria criteria, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<MediationProcess> query = cb.createQuery(MediationProcess.class);
        Root<MediationProcess> process = query.from(MediationProcess.class);
        
        List<Predicate> predicates = buildPredicates(cb, process, criteria);
        
        if (!predicates.isEmpty()) {
            query.where(predicates.toArray(new Predicate[0]));
        }
        
        applySorting(cb, query, process, pageable);
        
        TypedQuery<MediationProcess> typedQuery = entityManager.createQuery(query);
        long total = getTotalCount(cb, criteria);
        
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        
        List<MediationProcess> processes = typedQuery.getResultList();
        return new PageImpl<>(processes, pageable, total);
    }
    
    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<MediationProcess> process, 
                                           MediationProcessSearchCriteria criteria) {
        List<Predicate> predicates = new ArrayList<>();
        
        if (criteria.getId() != null) {
            predicates.add(cb.equal(process.get("id"), criteria.getId()));
        }
        
        if (criteria.getConfigurationId() != null) {
            predicates.add(cb.equal(process.get("configurationId"), criteria.getConfigurationId()));
        }
        
        if (criteria.getStartDateFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(process.get("startDatetime"), criteria.getStartDateFrom()));
        }
        
        if (criteria.getStartDateTo() != null) {
            predicates.add(cb.lessThanOrEqualTo(process.get("startDatetime"), criteria.getStartDateTo()));
        }
        
        if (criteria.getEndDateFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(process.get("endDatetime"), criteria.getEndDateFrom()));
        }
        
        if (criteria.getEndDateTo() != null) {
            predicates.add(cb.lessThanOrEqualTo(process.get("endDatetime"), criteria.getEndDateTo()));
        }
        
        if (criteria.getOrdersAffectedMin() != null) {
            predicates.add(cb.greaterThanOrEqualTo(process.get("ordersAffected"), criteria.getOrdersAffectedMin()));
        }
        
        if (criteria.getOrdersAffectedMax() != null) {
            predicates.add(cb.lessThanOrEqualTo(process.get("ordersAffected"), criteria.getOrdersAffectedMax()));
        }
        
        return predicates;
    }
    
    private void applySorting(CriteriaBuilder cb, CriteriaQuery<MediationProcess> query, 
                             Root<MediationProcess> process, Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            List<Order> orders = new ArrayList<>();
            pageable.getSort().forEach(order -> {
                String property = order.getProperty();
                Path<?> path = process.get(property);
                
                if (order.isAscending()) {
                    orders.add(cb.asc(path));
                } else {
                    orders.add(cb.desc(path));
                }
            });
            query.orderBy(orders);
        }
    }
    
    private long getTotalCount(CriteriaBuilder cb, MediationProcessSearchCriteria criteria) {
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<MediationProcess> countRoot = countQuery.from(MediationProcess.class);
        
        List<Predicate> countPredicates = buildPredicates(cb, countRoot, criteria);
        
        countQuery.select(cb.count(countRoot));
        if (!countPredicates.isEmpty()) {
            countQuery.where(countPredicates.toArray(new Predicate[0]));
        }
        
        return entityManager.createQuery(countQuery).getSingleResult();
    }
}
