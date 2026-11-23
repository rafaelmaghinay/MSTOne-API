package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.StockTransferStatus;
import com.mstiniofoodplant.mstone.model.StockTransfer;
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
public interface StockTransferRepository extends JpaRepository<StockTransfer, UUID>, JpaSpecificationExecutor<StockTransfer> {
    Optional<StockTransfer> findByTransferNumberIgnoreCase(String transferNumber);
    boolean existsByTransferNumberIgnoreCase(String transferNumber);

    long countByTransferNumberStartingWith(String prefix);

    default List<StockTransfer> searchTransfers(
            StockTransferStatus status,
            UUID sourceWarehouseId,
            UUID destinationWarehouseId,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        Specification<StockTransfer> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (sourceWarehouseId != null) {
                predicates.add(cb.equal(root.get("sourceWarehouse").get("id"), sourceWarehouseId));
            }
            if (destinationWarehouseId != null) {
                predicates.add(cb.equal(root.get("destinationWarehouse").get("id"), destinationWarehouseId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("transferDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("transferDate"), endDate));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("transferNumber")), pattern),
                        cb.like(cb.lower(root.get("purpose")), pattern),
                        cb.like(cb.lower(root.get("remarks")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Sort sort = Sort.by(Sort.Direction.DESC, "transferDate", "createdAt");
        return findAll(spec, sort);
    }
}
