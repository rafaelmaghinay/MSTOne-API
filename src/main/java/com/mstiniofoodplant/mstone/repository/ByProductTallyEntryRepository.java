package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ByProductTallyEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ByProductTallyEntryRepository extends JpaRepository<ByProductTallyEntry, UUID> {

    List<ByProductTallyEntry> findByReportIdOrderBySkuCodeAscEntryOrderAsc(UUID reportId);

    void deleteByReportId(UUID reportId);
}
