package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProductionOutput;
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
public interface ProductionOutputRepository extends JpaRepository<ProductionOutput, UUID>, JpaSpecificationExecutor<ProductionOutput> {

    Optional<ProductionOutput> findByProductionOrderId(UUID productionOrderId);

    Optional<ProductionOutput> findByOutputNumber(String outputNumber);

    boolean existsByProductionOrderId(UUID productionOrderId);

    @Query("SELECT o.outputNumber FROM ProductionOutput o WHERE o.outputNumber LIKE CONCAT(:prefix, '%') ORDER BY o.outputNumber DESC")
    List<String> findTopOutputNumbersByPrefix(@Param("prefix") String prefix);

    default List<ProductionOutput> findFiltered(
            UUID orderId,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        Specification<ProductionOutput> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (orderId != null) {
                predicates.add(cb.equal(root.get("productionOrder").get("id"), orderId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("recordedAt"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("recordedAt"), endDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.DESC, "recordedAt"));
    }
}
