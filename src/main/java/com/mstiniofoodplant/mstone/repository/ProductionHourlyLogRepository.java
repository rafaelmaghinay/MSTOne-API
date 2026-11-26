package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.HourlyLogStatus;
import com.mstiniofoodplant.mstone.model.ProductionHourlyLog;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductionHourlyLogRepository extends JpaRepository<ProductionHourlyLog, UUID>, JpaSpecificationExecutor<ProductionHourlyLog> {

    List<ProductionHourlyLog> findByProductionOrderIdOrderByStartTimeAsc(UUID productionOrderId);

    Optional<ProductionHourlyLog> findByProductionOrderIdAndStartTimeAndEndTime(UUID productionOrderId, LocalTime startTime, LocalTime endTime);

    default List<ProductionHourlyLog> findOverlappingLogs(
            UUID orderId,
            LocalTime startTime,
            LocalTime endTime,
            UUID excludeId) {
        Specification<ProductionHourlyLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("productionOrder").get("id"), orderId));
            if (excludeId != null) {
                predicates.add(cb.notEqual(root.get("id"), excludeId));
            }
            predicates.add(cb.lessThan(root.get("startTime"), endTime));
            predicates.add(cb.greaterThan(root.get("endTime"), startTime));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec);
    }

    default List<ProductionHourlyLog> findFiltered(
            UUID orderId,
            HourlyLogStatus status,
            LocalTime startTime,
            LocalTime endTime) {
        Specification<ProductionHourlyLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (orderId != null) {
                predicates.add(cb.equal(root.get("productionOrder").get("id"), orderId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (startTime != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"), startTime));
            }
            if (endTime != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("endTime"), endTime));
            }
            if (query != null) {
                query.orderBy(
                        cb.desc(root.get("productionOrder").get("productionDate")),
                        cb.asc(root.get("startTime"))
                );
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec);
    }

    @Query("SELECT COALESCE(SUM(l.actualHeads), 0) FROM ProductionHourlyLog l WHERE l.productionOrder.id = :orderId")
    int sumActualHeadsByProductionOrderId(@Param("orderId") UUID orderId);
}
