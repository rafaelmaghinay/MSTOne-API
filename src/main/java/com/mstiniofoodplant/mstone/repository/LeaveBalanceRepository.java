package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, UUID> {

    @Query("SELECT l FROM LeaveBalance l WHERE l.employee.id = :employeeId")
    List<LeaveBalance> findByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT l FROM LeaveBalance l WHERE l.employee.id = :employeeId AND l.leaveYear = :leaveYear")
    List<LeaveBalance> findByEmployeeIdAndLeaveYear(
            @Param("employeeId") UUID employeeId,
            @Param("leaveYear") Integer leaveYear);

    @Query("SELECT l FROM LeaveBalance l WHERE l.employee.id = :employeeId AND l.leaveType.id = :leaveTypeId AND l.leaveYear = :leaveYear")
    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
            @Param("employeeId") UUID employeeId,
            @Param("leaveTypeId") UUID leaveTypeId,
            @Param("leaveYear") Integer leaveYear);

    @Query("SELECT l FROM LeaveBalance l WHERE l.leaveYear = :leaveYear")
    List<LeaveBalance> findByLeaveYear(@Param("leaveYear") Integer leaveYear);

    @Query("SELECT l FROM LeaveBalance l WHERE l.leaveType.id = :leaveTypeId AND l.leaveYear = :leaveYear")
    List<LeaveBalance> findByLeaveTypeIdAndLeaveYear(
            @Param("leaveTypeId") UUID leaveTypeId,
            @Param("leaveYear") Integer leaveYear);
}
