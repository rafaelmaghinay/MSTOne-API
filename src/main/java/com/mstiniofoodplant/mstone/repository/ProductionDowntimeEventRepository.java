package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProductionDowntimeEvent;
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
public interface ProductionDowntimeEventRepository extends JpaRepository<ProductionDowntimeEvent, UUID>, JpaSpecificationExecutor<ProductionDowntimeEvent> {

    List<ProductionDowntimeEvent> findByProductionOrderIdOrderByStartTimeAsc(UUID productionOrderId);

    Optional<ProductionDowntimeEvent> findByEventNumber(String eventNumber);

    @Query("SELECT e.eventNumber FROM ProductionDowntimeEvent e WHERE e.eventNumber LIKE CONCAT(:prefix, '%') ORDER BY e.eventNumber DESC")
    List<String> findTopEventNumbersByPrefix(@Param("prefix") String prefix);

    default List<ProductionDowntimeEvent> findFiltered(
            UUID orderId,
            UUID categoryId,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        Specification<ProductionDowntimeEvent> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (orderId != null) {
                predicates.add(cb.equal(root.get("productionOrder").get("id"), orderId));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("downtimeCategory").get("id"), categoryId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("endTime"), endDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.DESC, "startTime"));
    }

    @Query("SELECT COALESCE(SUM(e.durationMinutes), 0) FROM ProductionDowntimeEvent e WHERE e.productionOrder.id = :orderId")
    int sumDurationMinutesByProductionOrderId(@Param("orderId") UUID orderId);

    int countByProductionOrderId(UUID orderId);
}
