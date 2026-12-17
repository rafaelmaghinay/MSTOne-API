package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import com.mstiniofoodplant.mstone.model.DailyAttendance;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DailyAttendanceRepository extends JpaRepository<DailyAttendance, UUID>, JpaSpecificationExecutor<DailyAttendance> {

    Optional<DailyAttendance> findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(UUID employeeId);

    @EntityGraph(attributePaths = {"employee", "employee.department"})
    List<DailyAttendance> findByWorkDate(LocalDate workDate);

    @EntityGraph(attributePaths = {"employee", "employee.department"})
    List<DailyAttendance> findByWorkDateBetween(LocalDate startDate, LocalDate endDate);

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.department", "checkedInBy", "checkedOutBy", "adjustedBy"})
    Page<DailyAttendance> findAll(Specification<DailyAttendance> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.department", "checkedInBy", "checkedOutBy", "adjustedBy"})
    List<DailyAttendance> findAll(Specification<DailyAttendance> spec, Sort sort);

    default Specification<DailyAttendance> buildFilterSpecification(
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            AttendanceStatus status,
            GmpCheckStatus gmpStatus,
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
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (gmpStatus != null) {
                predicates.add(cb.equal(root.get("gmpStatus"), gmpStatus));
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

    default Page<DailyAttendance> searchAttendancesPaged(
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            AttendanceStatus status,
            GmpCheckStatus gmpStatus,
            String search,
            Pageable pageable) {
        return findAll(
                buildFilterSpecification(startDate, endDate, departmentId, status, gmpStatus, search),
                pageable
        );
    }

    default List<DailyAttendance> searchAttendancesAll(
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            AttendanceStatus status,
            GmpCheckStatus gmpStatus,
            String search,
            Sort sort) {
        return findAll(
                buildFilterSpecification(startDate, endDate, departmentId, status, gmpStatus, search),
                sort
        );
    }
}
