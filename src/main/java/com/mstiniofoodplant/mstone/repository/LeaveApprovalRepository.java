package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.LeaveApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeaveApprovalRepository extends JpaRepository<LeaveApproval, UUID> {

    @Query("SELECT a FROM LeaveApproval a WHERE a.leaveRequest.id = :leaveRequestId")
    List<LeaveApproval> findByLeaveRequestId(@Param("leaveRequestId") UUID leaveRequestId);

    @Query("SELECT a FROM LeaveApproval a WHERE a.leaveRequest.id = :leaveRequestId ORDER BY a.createdAt ASC")
    List<LeaveApproval> findByLeaveRequestIdOrderByCreatedAtAsc(@Param("leaveRequestId") UUID leaveRequestId);

    @Query("SELECT a FROM LeaveApproval a WHERE a.approver.id = :approverId")
    List<LeaveApproval> findByApproverId(@Param("approverId") UUID approverId);

    @Query("SELECT a FROM LeaveApproval a WHERE a.leaveRequest.id = :leaveRequestId AND a.approvalStage = :approvalStage")
    Optional<LeaveApproval> findByLeaveRequestIdAndApprovalStage(
            @Param("leaveRequestId") UUID leaveRequestId,
            @Param("approvalStage") String approvalStage);

    List<LeaveApproval> findByDecision(String decision);

    List<LeaveApproval> findByDecisionAndApprovalStage(String decision, String approvalStage);

    @Query("SELECT a FROM LeaveApproval a WHERE a.leaveRequest.id = :leaveRequestId AND a.decision = :decision")
    Optional<LeaveApproval> findByLeaveRequestIdAndDecision(
            @Param("leaveRequestId") UUID leaveRequestId,
            @Param("decision") String decision);
}
