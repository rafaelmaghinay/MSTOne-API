package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ByProductRecoveryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ByProductRecoveryItemRepository extends JpaRepository<ByProductRecoveryItem, UUID> {

    List<ByProductRecoveryItem> findByReportIdOrderBySkuOrderAsc(UUID reportId);

    void deleteByReportId(UUID reportId);
}
