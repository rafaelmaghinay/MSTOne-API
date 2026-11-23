package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.StockIssuanceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StockIssuanceItemRepository extends JpaRepository<StockIssuanceItem, UUID> {
    List<StockIssuanceItem> findAllByIssuanceId(UUID issuanceId);
    List<StockIssuanceItem> findAllByAssetId(UUID assetId);
}
