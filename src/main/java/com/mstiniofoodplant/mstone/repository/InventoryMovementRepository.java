package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.InventoryMovementType;
import com.mstiniofoodplant.mstone.model.InventoryMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {
    List<InventoryMovement> findAllByItemIdOrderByMovementDateDesc(UUID itemId);

    @Query("SELECT m FROM InventoryMovement m " +
           "WHERE (:itemId IS NULL OR m.item.id = :itemId) " +
           "AND (:movementType IS NULL OR m.movementType = :movementType) " +
           "AND (:startDate IS NULL OR m.movementDate >= :startDate) " +
           "AND (:endDate IS NULL OR m.movementDate <= :endDate) " +
           "ORDER BY m.movementDate DESC")
    List<InventoryMovement> searchMovements(
            @Param("itemId") UUID itemId,
            @Param("movementType") InventoryMovementType movementType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
