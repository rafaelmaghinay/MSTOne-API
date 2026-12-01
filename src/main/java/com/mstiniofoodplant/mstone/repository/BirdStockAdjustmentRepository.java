package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentStatus;
import com.mstiniofoodplant.mstone.model.BirdStockAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BirdStockAdjustmentRepository extends JpaRepository<BirdStockAdjustment, UUID> {
    List<BirdStockAdjustment> findAllByOrderByRequestedAtDesc();
    List<BirdStockAdjustment> findByStatusOrderByRequestedAtDesc(BirdStockAdjustmentStatus status);
    List<BirdStockAdjustment> findByReferenceCountId(UUID referenceCountId);

    @Query("SELECT a.adjustmentNumber FROM BirdStockAdjustment a WHERE a.adjustmentNumber LIKE CONCAT(:prefix, '%') ORDER BY a.adjustmentNumber DESC")
    List<String> findTopAdjustmentNumbersByPrefix(@Param("prefix") String prefix);
}
