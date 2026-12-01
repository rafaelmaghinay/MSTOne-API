package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.BirdStockReleaseStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseType;
import com.mstiniofoodplant.mstone.model.BirdStockRelease;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface BirdStockReleaseRepository extends JpaRepository<BirdStockRelease, UUID> {
    List<BirdStockRelease> findAllByOrderByReleasedAtDesc();
    List<BirdStockRelease> findByReleaseTypeOrderByReleasedAtDesc(BirdStockReleaseType type);
    List<BirdStockRelease> findByReleaseDateBetweenOrderByReleaseDateDescReleasedAtDesc(LocalDate start, LocalDate end);
    List<BirdStockRelease> findByReleaseTypeAndReleaseDateBetweenOrderByReleaseDateDescReleasedAtDesc(BirdStockReleaseType type, LocalDate start, LocalDate end);
    List<BirdStockRelease> findByProductionOrderId(UUID productionOrderId);
    boolean existsByDispatchReferenceIgnoreCaseAndStatusNot(String dispatchReference, BirdStockReleaseStatus status);

    @Query("SELECT r.releaseNumber FROM BirdStockRelease r WHERE r.releaseNumber LIKE CONCAT(:prefix, '%') ORDER BY r.releaseNumber DESC")
    List<String> findTopReleaseNumbersByPrefix(@Param("prefix") String prefix);
}
