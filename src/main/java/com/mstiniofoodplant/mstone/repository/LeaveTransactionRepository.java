package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.LeaveTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveTransactionRepository extends JpaRepository<LeaveTransaction, UUID> {

    @Query("SELECT t FROM LeaveTransaction t WHERE t.employee.id = :employeeId ORDER BY t.createdAt DESC")
    List<LeaveTransaction> findByEmployeeIdOrderByCreatedAtDesc(@Param("employeeId") UUID employeeId);

    @Query("SELECT t FROM LeaveTransaction t WHERE t.employee.id = :employeeId AND t.leaveType.id = :leaveTypeId")
    List<LeaveTransaction> findByEmployeeIdAndLeaveTypeId(
            @Param("employeeId") UUID employeeId,
            @Param("leaveTypeId") UUID leaveTypeId);

    @Query("SELECT t FROM LeaveTransaction t WHERE t.leaveRequest.id = :leaveRequestId")
    List<LeaveTransaction> findByLeaveRequestId(@Param("leaveRequestId") UUID leaveRequestId);
}
