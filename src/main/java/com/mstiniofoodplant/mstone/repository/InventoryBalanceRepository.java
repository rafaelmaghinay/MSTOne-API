package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.InventoryBalance;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryBalanceRepository extends JpaRepository<InventoryBalance, UUID>, JpaSpecificationExecutor<InventoryBalance> {
    Optional<InventoryBalance> findByItemIdAndLocationId(UUID itemId, UUID locationId);

    List<InventoryBalance> findAllByItemId(UUID itemId);
    List<InventoryBalance> findAllByLocationId(UUID locationId);
    List<InventoryBalance> findAllByLocationWarehouseId(UUID warehouseId);

    @Query("SELECT COALESCE(SUM(b.quantityOnHand), 0) FROM InventoryBalance b WHERE b.item.id = :itemId")
    BigDecimal getTotalOnHandByItemId(@Param("itemId") UUID itemId);

    @Query("SELECT COALESCE(SUM(b.quantityReserved), 0) FROM InventoryBalance b WHERE b.item.id = :itemId")
    BigDecimal getTotalReservedByItemId(@Param("itemId") UUID itemId);

    @Query("SELECT b.item.id, COALESCE(SUM(b.quantityOnHand), 0), COALESCE(SUM(b.quantityReserved), 0) " +
           "FROM InventoryBalance b WHERE b.item.id IN :itemIds GROUP BY b.item.id")
    List<Object[]> getTotalsByItemIds(@Param("itemIds") List<UUID> itemIds);

    @Query("SELECT b.item.id, COALESCE(SUM(b.quantityOnHand), 0), COALESCE(SUM(b.quantityReserved), 0) " +
           "FROM InventoryBalance b WHERE b.item.isActive = true GROUP BY b.item.id")
    List<Object[]> getTotalsForAllActiveItems();

    @Query("SELECT b FROM InventoryBalance b " +
           "LEFT JOIN FETCH b.location l " +
           "LEFT JOIN FETCH l.warehouse " +
           "WHERE b.item.id IN :itemIds")
    List<InventoryBalance> findAllWithLocationByItemIdIn(@Param("itemIds") List<UUID> itemIds);

    default List<InventoryBalance> searchBalances(
            UUID itemId,
            UUID locationId,
            UUID warehouseId) {
        Specification<InventoryBalance> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (itemId != null) {
                predicates.add(cb.equal(root.get("item").get("id"), itemId));
            }
            if (locationId != null) {
                predicates.add(cb.equal(root.get("location").get("id"), locationId));
            }
            if (warehouseId != null) {
                predicates.add(cb.equal(root.get("location").get("warehouse").get("id"), warehouseId));
            }
            if (query != null) {
                query.orderBy(
                        cb.asc(root.get("item").get("itemCode")),
                        cb.asc(root.get("location").get("locationCode"))
                );
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec);
    }
}
