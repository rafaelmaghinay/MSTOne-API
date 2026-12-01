package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockMovementType;
import com.mstiniofoodplant.mstone.model.BirdStockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface BirdStockMovementRepository extends JpaRepository<BirdStockMovement, UUID> {
    List<BirdStockMovement> findAllByOrderByMovementDateDescCreatedAtDesc();
    List<BirdStockMovement> findByMovementDateBetweenOrderByMovementDateDescCreatedAtDesc(LocalDateTime start, LocalDateTime end);
    List<BirdStockMovement> findByProductIdOrderByMovementDateDesc(UUID productId);
    List<BirdStockMovement> findByLocationIdOrderByMovementDateDesc(UUID locationId);
    List<BirdStockMovement> findByProductStockCategoryOrderByMovementDateDesc(BirdStockCategory category);
    List<BirdStockMovement> findByMovementTypeOrderByMovementDateDesc(BirdStockMovementType type);

    @Query("SELECT m.movementNumber FROM BirdStockMovement m WHERE m.movementNumber LIKE CONCAT(:prefix, '%') ORDER BY m.movementNumber DESC")
    List<String> findTopMovementNumbersByPrefix(@Param("prefix") String prefix);
}
