package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, UUID>, JpaSpecificationExecutor<ProductionOrder> {

    Optional<ProductionOrder> findByOrderNumber(String orderNumber);

    List<ProductionOrder> findByScheduleId(UUID scheduleId);

    List<ProductionOrder> findByProductionDate(LocalDate productionDate);

    List<ProductionOrder> findByProductionDateBetweenOrderByProductionDateDesc(LocalDate startDate, LocalDate endDate);

    List<ProductionOrder> findByStatus(ProductionOrderStatus status);

    List<ProductionOrder> findByStatusIn(List<ProductionOrderStatus> statuses);

    List<ProductionOrder> findByLineLeaderId(UUID lineLeaderId);

    List<ProductionOrder> findBySupervisorId(UUID supervisorId);

    default List<ProductionOrder> findFiltered(
            ProductionOrderStatus status,
            LocalDate startDate,
            LocalDate endDate,
            UUID lineLeaderId,
            UUID supervisorId) {
        Specification<ProductionOrder> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("productionDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("productionDate"), endDate));
            }
            if (lineLeaderId != null) {
                predicates.add(cb.equal(root.get("lineLeader").get("id"), lineLeaderId));
            }
            if (supervisorId != null) {
                predicates.add(cb.equal(root.get("supervisor").get("id"), supervisorId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.DESC, "productionDate", "createdAt"));
    }

    @Query("SELECT po.orderNumber FROM ProductionOrder po WHERE po.orderNumber LIKE :prefix% ORDER BY po.orderNumber DESC")
    List<String> findTopOrderNumbersByPrefix(@Param("prefix") String prefix);

    boolean existsByScheduleId(UUID scheduleId);
}
