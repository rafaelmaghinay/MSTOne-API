package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.MarinationBatchStatus;
import com.mstiniofoodplant.mstone.model.MarinationBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface MarinationBatchRepository extends JpaRepository<MarinationBatch, UUID> {
    List<MarinationBatch> findAllByOrderByCreatedAtDesc();
    List<MarinationBatch> findByStatusOrderByRequiredCompletionAtAsc(MarinationBatchStatus status);
    List<MarinationBatch> findByStatusInOrderByRequiredCompletionAtAsc(List<MarinationBatchStatus> statuses);
    List<MarinationBatch> findByProductionOrderIdOrderByCreatedAtDesc(UUID productionOrderId);
    List<MarinationBatch> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    @Query("SELECT b.batchNumber FROM MarinationBatch b WHERE b.batchNumber LIKE CONCAT(:prefix, '%') ORDER BY b.batchNumber DESC")
    List<String> findTopBatchNumbersByPrefix(@Param("prefix") String prefix);
}
