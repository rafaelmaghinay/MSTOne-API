package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.StockIssuanceStatus;
import com.mstiniofoodplant.mstone.model.StockIssuance;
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
public interface StockIssuanceRepository extends JpaRepository<StockIssuance, UUID>, JpaSpecificationExecutor<StockIssuance> {
    Optional<StockIssuance> findByIssuanceNumberIgnoreCase(String issuanceNumber);
    boolean existsByIssuanceNumberIgnoreCase(String issuanceNumber);

    long countByIssuanceNumberStartingWith(String prefix);

    List<StockIssuance> findAllByIssuedToIdOrderByIssuanceDateDescCreatedAtDesc(UUID employeeId);

    @Query("SELECT YEAR(i.issuanceDate), MONTH(i.issuanceDate), COUNT(i) " +
           "FROM StockIssuance i " +
           "WHERE i.status NOT IN :excludedStatuses AND i.issuanceDate >= :fromDate " +
           "GROUP BY YEAR(i.issuanceDate), MONTH(i.issuanceDate)")
    List<Object[]> aggregateMonthlyIssuanceCounts(
            @Param("excludedStatuses") List<StockIssuanceStatus> excludedStatuses,
            @Param("fromDate") LocalDate fromDate);

    default List<StockIssuance> searchIssuances(
            StockIssuanceStatus status,
            UUID employeeId,
            UUID departmentId,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        Specification<StockIssuance> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (employeeId != null) {
                predicates.add(cb.equal(root.get("issuedTo").get("id"), employeeId));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("issuanceDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("issuanceDate"), endDate));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("issuanceNumber")), pattern),
                        cb.like(cb.lower(root.get("purpose")), pattern),
                        cb.like(cb.lower(root.get("remarks")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Sort sort = Sort.by(Sort.Direction.DESC, "issuanceDate", "createdAt");
        return findAll(spec, sort);
    }
}
