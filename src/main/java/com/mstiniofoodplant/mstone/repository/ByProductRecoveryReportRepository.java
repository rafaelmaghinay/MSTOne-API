package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ByProductRecoveryReport;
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
public interface ByProductRecoveryReportRepository
        extends JpaRepository<ByProductRecoveryReport, UUID>, JpaSpecificationExecutor<ByProductRecoveryReport> {

    Optional<ByProductRecoveryReport> findByProductionOrderId(UUID productionOrderId);

    boolean existsByProductionOrderId(UUID productionOrderId);

    @Query("SELECT r.reportNumber FROM ByProductRecoveryReport r WHERE r.reportNumber LIKE :prefix% ORDER BY r.reportNumber DESC")
    List<String> findTopReportNumbersByPrefix(@Param("prefix") String prefix);

    default List<ByProductRecoveryReport> findFiltered(UUID orderId, LocalDate startDate, LocalDate endDate) {
        Specification<ByProductRecoveryReport> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (orderId != null) {
                predicates.add(cb.equal(root.get("productionOrder").get("id"), orderId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("reportDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("reportDate"), endDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.DESC, "reportDate", "createdAt"));
    }
}
