package com.jbilling.mediation.repository;

import com.jbilling.mediation.entity.MediationErrorRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MediationErrorRecordRepository extends JpaRepository<MediationErrorRecord, Integer> {
    
    List<MediationErrorRecord> findByMediationProcessId(Integer mediationProcessId);
    
    List<MediationErrorRecord> findByMediationRecordId(Integer mediationRecordId);
}
