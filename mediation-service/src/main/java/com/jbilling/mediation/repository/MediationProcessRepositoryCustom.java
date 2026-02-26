package com.jbilling.mediation.repository;

import com.jbilling.mediation.dto.MediationProcessSearchCriteria;
import com.jbilling.mediation.entity.MediationProcess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MediationProcessRepositoryCustom {
    Page<MediationProcess> findByCriteria(MediationProcessSearchCriteria criteria, Pageable pageable);
}
