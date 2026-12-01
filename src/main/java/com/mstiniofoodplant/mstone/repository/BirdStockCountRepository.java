package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.BirdStockCountStatus;
import com.mstiniofoodplant.mstone.model.BirdStockCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface BirdStockCountRepository extends JpaRepository<BirdStockCount, UUID> {
    List<BirdStockCount> findAllByOrderByCountDateDescCreatedAtDesc();
    List<BirdStockCount> findByStatusOrderByCountDateDescCreatedAtDesc(BirdStockCountStatus status);
    List<BirdStockCount> findByHasDiscrepancyTrueOrderByFinalizedAtDesc();
    List<BirdStockCount> findByCountDateBetweenOrderByCountDateDescCreatedAtDesc(LocalDate start, LocalDate end);

    @Query("SELECT c.countNumber FROM BirdStockCount c WHERE c.countNumber LIKE CONCAT(:prefix, '%') ORDER BY c.countNumber DESC")
    List<String> findTopCountNumbersByPrefix(@Param("prefix") String prefix);
}
