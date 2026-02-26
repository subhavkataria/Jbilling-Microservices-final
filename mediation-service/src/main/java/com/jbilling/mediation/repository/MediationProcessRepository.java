package com.jbilling.mediation.repository;

import com.jbilling.mediation.entity.MediationProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MediationProcessRepository extends JpaRepository<MediationProcess, Integer>, MediationProcessRepositoryCustom {
    List<MediationProcess> findByConfigurationIdOrderByStartDatetimeDesc(Integer configurationId);
}
