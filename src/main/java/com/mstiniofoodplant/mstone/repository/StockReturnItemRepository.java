package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.StockReturnItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StockReturnItemRepository extends JpaRepository<StockReturnItem, UUID> {
    List<StockReturnItem> findAllByStockReturnId(UUID stockReturnId);
    List<StockReturnItem> findAllByIssuanceItemId(UUID issuanceItemId);
    List<StockReturnItem> findAllByAssetId(UUID assetId);
}
