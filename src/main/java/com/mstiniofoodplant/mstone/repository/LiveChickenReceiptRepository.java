package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LiveChickenReceiptRepository extends JpaRepository<LiveChickenReceipt, UUID>, JpaSpecificationExecutor<LiveChickenReceipt> {

    Optional<LiveChickenReceipt> findByReceivingNumber(String receivingNumber);

    List<LiveChickenReceipt> findByProductionOrderIdOrderByArrivalTimeAsc(UUID productionOrderId);

    List<LiveChickenReceipt> findByProductionOrderId(UUID productionOrderId);

    default List<LiveChickenReceipt> findFiltered(
            UUID orderId,
            String supplierName,
            String plateNumber,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        Specification<LiveChickenReceipt> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (orderId != null) {
                predicates.add(cb.equal(root.get("productionOrder").get("id"), orderId));
            }
            if (supplierName != null && !supplierName.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("supplierName")), "%" + supplierName.trim().toLowerCase() + "%"));
            }
            if (plateNumber != null && !plateNumber.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("plateNumber")), "%" + plateNumber.trim().toLowerCase() + "%"));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("arrivalTime"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("arrivalTime"), endDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Sort sort = Sort.by(Sort.Direction.DESC, "arrivalTime", "createdAt");
        return findAll(spec, sort);
    }

    @Query("SELECT r.receivingNumber FROM LiveChickenReceipt r WHERE r.receivingNumber LIKE :prefix% ORDER BY r.receivingNumber DESC")
    List<String> findTopReceivingNumbersByPrefix(@Param("prefix") String prefix);

    long countByProductionOrderId(UUID productionOrderId);

    boolean existsByBirdStockReleaseId(UUID birdStockReleaseId);
}
