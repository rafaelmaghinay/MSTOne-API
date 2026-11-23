package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.LeaveAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveAttachmentRepository extends JpaRepository<LeaveAttachment, UUID> {

    @Query("SELECT a FROM LeaveAttachment a WHERE a.leaveRequest.id = :leaveRequestId")
    List<LeaveAttachment> findByLeaveRequestId(@Param("leaveRequestId") UUID leaveRequestId);
}
