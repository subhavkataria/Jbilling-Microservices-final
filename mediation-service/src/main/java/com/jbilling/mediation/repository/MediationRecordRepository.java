package com.jbilling.mediation.repository;

import com.jbilling.mediation.entity.MediationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MediationRecordRepository extends JpaRepository<MediationRecord, Integer> {
    List<MediationRecord> findByMediationProcessId(Integer processId);
    List<MediationRecord> findByStatusId(Integer statusId);
}
