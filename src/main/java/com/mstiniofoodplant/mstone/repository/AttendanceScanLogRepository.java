package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import com.mstiniofoodplant.mstone.model.AttendanceScanLog;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceScanLogRepository extends JpaRepository<AttendanceScanLog, UUID> {

    @EntityGraph(attributePaths = {"employee", "employee.department", "scannedBy"})
    List<AttendanceScanLog> findByAttendanceIdOrderByScannedAtAsc(UUID attendanceId);

    Optional<AttendanceScanLog> findFirstByEmployeeIdOrderByScannedAtDesc(UUID employeeId);

    @EntityGraph(attributePaths = {"employee", "employee.department", "scannedBy"})
    List<AttendanceScanLog> findTop50ByScannedByIdAndScannedAtBetweenOrderByScannedAtDesc(
            UUID scannedById,
            LocalDateTime start,
            LocalDateTime end);

    long countByGmpStatusAndScannedAtBetween(
            GmpCheckStatus gmpStatus,
            LocalDateTime start,
            LocalDateTime end);
}
