package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.BirdStockTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BirdStockTransferRepository extends JpaRepository<BirdStockTransfer, UUID> {
    List<BirdStockTransfer> findAllByOrderByTransferredAtDesc();

    @Query("SELECT t.transferNumber FROM BirdStockTransfer t WHERE t.transferNumber LIKE CONCAT(:prefix, '%') ORDER BY t.transferNumber DESC")
    List<String> findTopTransferNumbersByPrefix(@Param("prefix") String prefix);
}
