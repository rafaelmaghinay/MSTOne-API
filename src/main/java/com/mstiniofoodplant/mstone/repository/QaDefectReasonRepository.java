package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.QaDefectReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QaDefectReasonRepository extends JpaRepository<QaDefectReason, UUID> {

    List<QaDefectReason> findByIsActiveTrueOrderByDisplayOrderAsc();

    List<QaDefectReason> findAllByOrderByDisplayOrderAsc();

    Optional<QaDefectReason> findByReasonCode(String reasonCode);
}
