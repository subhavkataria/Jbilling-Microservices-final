package com.jbilling.mediation.repository;

import com.jbilling.mediation.entity.MediationConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MediationConfigurationRepository extends JpaRepository<MediationConfiguration, Integer> {
    List<MediationConfiguration> findByEntityIdOrderByOrderValue(Integer entityId);
}
