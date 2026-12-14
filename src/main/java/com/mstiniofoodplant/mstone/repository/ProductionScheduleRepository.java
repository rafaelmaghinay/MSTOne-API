package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
import com.mstiniofoodplant.mstone.model.ProductionSchedule;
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
public interface ProductionScheduleRepository extends JpaRepository<ProductionSchedule, UUID>, JpaSpecificationExecutor<ProductionSchedule> {

    Optional<ProductionSchedule> findByScheduleNumber(String scheduleNumber);

    List<ProductionSchedule> findByProductionDate(LocalDate productionDate);

    List<ProductionSchedule> findByProductionDateBetweenOrderByProductionDateDesc(LocalDate startDate, LocalDate endDate);

    List<ProductionSchedule> findByStatus(ProductionScheduleStatus status);

    List<ProductionSchedule> findBySupervisorId(UUID supervisorId);

    List<ProductionSchedule> findByReceivingLeaderId(UUID receivingLeaderId);

    List<ProductionSchedule> findByDirtyQaId(UUID dirtyQaId);

    List<ProductionSchedule> findByCleanQaId(UUID cleanQaId);

    default List<ProductionSchedule> findFiltered(
            ProductionScheduleStatus status,
            LocalDate startDate,
            LocalDate endDate,
            UUID receivingLeaderId,
            UUID supervisorId,
            UUID dirtyQaId,
            UUID cleanQaId) {
        Specification<ProductionSchedule> spec = (root, query, cb) -> {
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
            if (receivingLeaderId != null) {
                predicates.add(cb.equal(root.get("receivingLeader").get("id"), receivingLeaderId));
            }
            if (supervisorId != null) {
                predicates.add(cb.equal(root.get("supervisor").get("id"), supervisorId));
            }
            if (dirtyQaId != null) {
                predicates.add(cb.equal(root.get("dirtyQa").get("id"), dirtyQaId));
            }
            if (cleanQaId != null) {
                predicates.add(cb.equal(root.get("cleanQa").get("id"), cleanQaId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.DESC, "productionDate", "createdAt"));
    }

    @Query("SELECT ps.scheduleNumber FROM ProductionSchedule ps WHERE ps.scheduleNumber LIKE :prefix% ORDER BY ps.scheduleNumber DESC")
    List<String> findTopScheduleNumbersByPrefix(@Param("prefix") String prefix);
}
