package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {
    Optional<LeaveRequest> findByRequestNumber(String requestNumber);

    @Query("SELECT r FROM LeaveRequest r WHERE r.employee.id = :employeeId")
    List<LeaveRequest> findByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT r FROM LeaveRequest r WHERE r.employee.id = :employeeId ORDER BY r.createdAt DESC")
    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(@Param("employeeId") UUID employeeId);

    List<LeaveRequest> findAllByOrderByCreatedAtDesc();

    @Query("SELECT r FROM LeaveRequest r WHERE r.filedBy.id = :filedById ORDER BY r.createdAt DESC")
    List<LeaveRequest> findByFiledByIdOrderByCreatedAtDesc(@Param("filedById") UUID filedById);

    @Query("SELECT r FROM LeaveRequest r WHERE r.employee.id = :employeeId OR r.filedBy.id = :employeeId ORDER BY r.createdAt DESC")
    List<LeaveRequest> findByEmployeeIdOrFiledByIdOrderByCreatedAtDesc(@Param("employeeId") UUID employeeId);

    List<LeaveRequest> findByStatus(String status);

    @Query("SELECT r FROM LeaveRequest r WHERE r.leaveType.id = :leaveTypeId")
    List<LeaveRequest> findByLeaveTypeId(@Param("leaveTypeId") UUID leaveTypeId);

    @Query("SELECT r FROM LeaveRequest r WHERE r.status = :status AND r.startDate <= :endDate AND r.endDate >= :startDate ORDER BY r.startDate ASC")
    List<LeaveRequest> findCalendarLeaves(
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
