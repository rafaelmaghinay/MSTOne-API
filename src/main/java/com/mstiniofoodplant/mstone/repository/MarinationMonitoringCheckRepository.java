package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.MarinationMonitoringCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MarinationMonitoringCheckRepository extends JpaRepository<MarinationMonitoringCheck, UUID> {
    List<MarinationMonitoringCheck> findByBatchIdOrderByCheckedAtDesc(UUID batchId);
}
