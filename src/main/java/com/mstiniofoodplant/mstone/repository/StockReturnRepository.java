package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.StockReturn;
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
public interface StockReturnRepository extends JpaRepository<StockReturn, UUID>, JpaSpecificationExecutor<StockReturn> {
    Optional<StockReturn> findByReturnNumberIgnoreCase(String returnNumber);
    boolean existsByReturnNumberIgnoreCase(String returnNumber);

    long countByReturnNumberStartingWith(String prefix);

    List<StockReturn> findAllByIssuanceId(UUID issuanceId);

    default List<StockReturn> searchReturns(
            UUID issuanceId,
            UUID returnedByEmployeeId,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        Specification<StockReturn> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (issuanceId != null) {
                predicates.add(cb.equal(root.get("issuance").get("id"), issuanceId));
            }
            if (returnedByEmployeeId != null) {
                predicates.add(cb.equal(root.get("returnedBy").get("id"), returnedByEmployeeId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("returnDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("returnDate"), endDate));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("returnNumber")), pattern),
                        cb.like(cb.lower(root.get("remarks")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Sort sort = Sort.by(Sort.Direction.DESC, "returnDate", "createdAt");
        return findAll(spec, sort);
    }
}
