package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.InventoryBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryBalanceRepository extends JpaRepository<InventoryBalance, UUID> {
    Optional<InventoryBalance> findByItemIdAndLocationId(UUID itemId, UUID locationId);

    List<InventoryBalance> findAllByItemId(UUID itemId);
    List<InventoryBalance> findAllByLocationId(UUID locationId);
    List<InventoryBalance> findAllByLocationWarehouseId(UUID warehouseId);

    @Query("SELECT COALESCE(SUM(b.quantityOnHand), 0) FROM InventoryBalance b WHERE b.item.id = :itemId")
    BigDecimal getTotalOnHandByItemId(@Param("itemId") UUID itemId);

    @Query("SELECT COALESCE(SUM(b.quantityReserved), 0) FROM InventoryBalance b WHERE b.item.id = :itemId")
    BigDecimal getTotalReservedByItemId(@Param("itemId") UUID itemId);

    @Query("SELECT b FROM InventoryBalance b " +
           "WHERE (:itemId IS NULL OR b.item.id = :itemId) " +
           "AND (:locationId IS NULL OR b.location.id = :locationId) " +
           "AND (:warehouseId IS NULL OR b.location.warehouse.id = :warehouseId) " +
           "ORDER BY b.item.itemCode ASC, b.location.locationCode ASC")
    List<InventoryBalance> searchBalances(
            @Param("itemId") UUID itemId,
            @Param("locationId") UUID locationId,
            @Param("warehouseId") UUID warehouseId);
}
