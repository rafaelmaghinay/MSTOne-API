package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.FcaDestination;
import com.mstiniofoodplant.mstone.model.FcaAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FcaAllocationRepository extends JpaRepository<FcaAllocation, UUID> {
    List<FcaAllocation> findAllByOrderByAllocationDateDescRecordedAtDesc();
    List<FcaAllocation> findByProductionOrderIdOrderByRecordedAtDesc(UUID productionOrderId);
    List<FcaAllocation> findByDestinationOrderByAllocationDateDescRecordedAtDesc(FcaDestination destination);
    List<FcaAllocation> findByAllocationDateBetweenOrderByAllocationDateDescRecordedAtDesc(LocalDate start, LocalDate end);
    Optional<FcaAllocation> findByHandoverReceiptId(UUID handoverReceiptId);

    @Query("SELECT a.allocationNumber FROM FcaAllocation a WHERE a.allocationNumber LIKE CONCAT(:prefix, '%') ORDER BY a.allocationNumber DESC")
    List<String> findTopAllocationNumbersByPrefix(@Param("prefix") String prefix);
}
