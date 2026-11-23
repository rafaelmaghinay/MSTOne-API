package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.AdjustmentReason;
import com.mstiniofoodplant.mstone.enums.AdjustmentStatus;
import com.mstiniofoodplant.mstone.model.InventoryAdjustment;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryAdjustmentRepository extends JpaRepository<InventoryAdjustment, UUID>, JpaSpecificationExecutor<InventoryAdjustment> {
    Optional<InventoryAdjustment> findByAdjustmentNumberIgnoreCase(String adjustmentNumber);
    boolean existsByAdjustmentNumberIgnoreCase(String adjustmentNumber);

    long countByAdjustmentNumberStartingWith(String prefix);

    default List<InventoryAdjustment> searchAdjustments(
            AdjustmentStatus status,
            UUID warehouseId,
            AdjustmentReason reason,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        Specification<InventoryAdjustment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (warehouseId != null) {
                predicates.add(cb.equal(root.get("warehouse").get("id"), warehouseId));
            }
            if (reason != null) {
                predicates.add(cb.equal(root.get("reason"), reason));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("adjustmentDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("adjustmentDate"), endDate));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("adjustmentNumber")), pattern),
                        cb.like(cb.lower(root.get("remarks")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Sort sort = Sort.by(Sort.Direction.DESC, "adjustmentDate", "createdAt");
        return findAll(spec, sort);
    }
}
