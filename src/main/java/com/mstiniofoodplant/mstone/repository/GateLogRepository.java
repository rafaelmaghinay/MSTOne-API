package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.GateDirection;
import com.mstiniofoodplant.mstone.model.GateLog;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GateLogRepository extends JpaRepository<GateLog, UUID>, JpaSpecificationExecutor<GateLog> {

    @EntityGraph(attributePaths = {"employee", "employee.department", "scannedBy", "adjustedBy"})
    Optional<GateLog> findByClientEventId(UUID clientEventId);

    Optional<GateLog> findFirstByEmployeeIdOrderByEventTimestampDesc(UUID employeeId);

    Optional<GateLog> findFirstByEmployeeIdAndEventTimestampBeforeOrderByEventTimestampDesc(
            UUID employeeId,
            LocalDateTime beforeTimestamp);

    @EntityGraph(attributePaths = {"employee", "employee.department", "scannedBy", "adjustedBy"})
    List<GateLog> findByWorkDateOrderByEventTimestampAsc(LocalDate workDate);

    @EntityGraph(attributePaths = {"employee", "employee.department", "scannedBy", "adjustedBy"})
    List<GateLog> findByWorkDateBetweenOrderByEventTimestampAsc(LocalDate startDate, LocalDate endDate);

    @EntityGraph(attributePaths = {"employee", "employee.department", "scannedBy", "adjustedBy"})
    List<GateLog> findTop50ByScannedByIdAndEventTimestampBetweenOrderByEventTimestampDesc(
            UUID scannedById,
            LocalDateTime start,
            LocalDateTime end);

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.department", "scannedBy", "adjustedBy"})
    Page<GateLog> findAll(Specification<GateLog> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.department", "scannedBy", "adjustedBy"})
    List<GateLog> findAll(Specification<GateLog> spec, Sort sort);

    default Specification<GateLog> buildFilterSpecification(
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            GateDirection direction,
            Boolean offlineOnly,
            String search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("workDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("workDate"), endDate));
            }
            if (departmentId != null) {
                var empJoin = root.join("employee", JoinType.INNER);
                var deptJoin = empJoin.join("department", JoinType.INNER);
                predicates.add(cb.equal(deptJoin.get("id"), departmentId));
            }
            if (direction != null) {
                predicates.add(cb.equal(root.get("direction"), direction));
            }
            if (Boolean.TRUE.equals(offlineOnly)) {
                predicates.add(cb.isTrue(root.get("wasOffline")));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                var emp = root.get("employee");
                predicates.add(cb.or(
                        cb.like(cb.lower(emp.get("employeeNumber")), pattern),
                        cb.like(cb.lower(emp.get("firstName")), pattern),
                        cb.like(cb.lower(emp.get("lastName")), pattern),
                        cb.like(
                                cb.lower(cb.concat(cb.concat(emp.get("firstName"), " "), emp.get("lastName"))),
                                pattern
                        )
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    default Page<GateLog> searchGateLogsPaged(
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            GateDirection direction,
            Boolean offlineOnly,
            String search,
            Pageable pageable) {
        return findAll(
                buildFilterSpecification(startDate, endDate, departmentId, direction, offlineOnly, search),
                pageable
        );
    }

    default List<GateLog> searchGateLogsAll(
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            GateDirection direction,
            Boolean offlineOnly,
            String search,
            Sort sort) {
        return findAll(
                buildFilterSpecification(startDate, endDate, departmentId, direction, offlineOnly, search),
                sort
        );
    }
}

