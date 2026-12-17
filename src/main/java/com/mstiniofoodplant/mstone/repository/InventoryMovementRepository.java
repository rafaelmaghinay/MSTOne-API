package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.InventoryMovementType;
import com.mstiniofoodplant.mstone.model.InventoryMovement;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID>, JpaSpecificationExecutor<InventoryMovement> {
    List<InventoryMovement> findAllByItemIdOrderByMovementDateDesc(UUID itemId);

    @EntityGraph(attributePaths = {"item", "fromLocation", "toLocation", "performedBy"})
    @Query("SELECT m FROM InventoryMovement m ORDER BY m.movementDate DESC, m.createdAt DESC")
    List<InventoryMovement> findRecentMovements(Pageable pageable);

    void deleteByReferenceIdAndMovementType(UUID referenceId, InventoryMovementType movementType);

    default List<InventoryMovement> searchMovements(
            UUID itemId,
            InventoryMovementType movementType,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        Specification<InventoryMovement> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (itemId != null) {
                predicates.add(cb.equal(root.get("item").get("id"), itemId));
            }
            if (movementType != null) {
                predicates.add(cb.equal(root.get("movementType"), movementType));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("movementDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("movementDate"), endDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.DESC, "movementDate"));
    }
}
