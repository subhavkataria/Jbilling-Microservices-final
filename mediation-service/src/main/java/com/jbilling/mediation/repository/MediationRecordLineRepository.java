package com.jbilling.mediation.repository;

import com.jbilling.mediation.entity.MediationRecordLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MediationRecordLineRepository extends JpaRepository<MediationRecordLine, Integer> {
    
    List<MediationRecordLine> findByMediationRecordId(Integer mediationRecordId);
}
