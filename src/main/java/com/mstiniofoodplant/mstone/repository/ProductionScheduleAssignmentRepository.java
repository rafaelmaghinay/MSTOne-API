package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProductionScheduleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductionScheduleAssignmentRepository extends JpaRepository<ProductionScheduleAssignment, UUID> {

    List<ProductionScheduleAssignment> findByScheduleIdOrderByAreaAscStationAscCreatedAtAsc(UUID scheduleId);

    void deleteByScheduleId(UUID scheduleId);

    Optional<ProductionScheduleAssignment> findByIdAndScheduleId(UUID id, UUID scheduleId);
}
