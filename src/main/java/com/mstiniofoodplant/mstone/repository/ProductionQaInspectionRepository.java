package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.model.ProductionQaInspection;
import jakarta.persistence.criteria.JoinType;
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
public interface ProductionQaInspectionRepository extends JpaRepository<ProductionQaInspection, UUID>, JpaSpecificationExecutor<ProductionQaInspection> {

    @Query("SELECT DISTINCT i FROM ProductionQaInspection i " +
           "LEFT JOIN FETCH i.defectReasons " +
           "LEFT JOIN FETCH i.recoveryDetails " +
           "WHERE i.productionOrder.id = :orderId " +
           "ORDER BY i.inspectedAt ASC")
    List<ProductionQaInspection> findByProductionOrderIdOrderByInspectedAtAsc(@Param("orderId") UUID orderId);

    Optional<ProductionQaInspection> findByInspectionNumber(String inspectionNumber);

    @Query("SELECT i.inspectionNumber FROM ProductionQaInspection i WHERE i.inspectionNumber LIKE CONCAT(:prefix, '%') ORDER BY i.inspectionNumber DESC")
    List<String> findTopInspectionNumbersByPrefix(@Param("prefix") String prefix);

    default List<ProductionQaInspection> findFiltered(
            UUID orderId,
            QaProductDisposition disposition,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        Specification<ProductionQaInspection> spec = (root, query, cb) -> {
            if (query != null && ProductionQaInspection.class.equals(query.getResultType())) {
                root.fetch("defectReasons", JoinType.LEFT);
                root.fetch("recoveryDetails", JoinType.LEFT);
                query.distinct(true);
            }
            List<Predicate> predicates = new ArrayList<>();
            if (orderId != null) {
                predicates.add(cb.equal(root.get("productionOrder").get("id"), orderId));
            }
            if (disposition != null) {
                predicates.add(cb.equal(root.get("disposition"), disposition));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("inspectedAt"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("inspectedAt"), endDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.DESC, "inspectedAt"));
    }

    @Query("SELECT COALESCE(SUM(i.affectedHeads), 0) FROM ProductionQaInspection i " +
           "WHERE i.productionOrder.id = :orderId AND i.disposition = :disposition")
    int sumAffectedHeadsByProductionOrderIdAndDisposition(
            @Param("orderId") UUID orderId,
            @Param("disposition") QaProductDisposition disposition);
}
