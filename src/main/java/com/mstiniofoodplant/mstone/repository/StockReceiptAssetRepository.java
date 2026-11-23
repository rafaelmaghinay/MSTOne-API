package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.StockReceiptAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockReceiptAssetRepository extends JpaRepository<StockReceiptAsset, UUID> {
    Optional<StockReceiptAsset> findByAssetTagIgnoreCase(String assetTag);
    boolean existsByAssetTagIgnoreCase(String assetTag);
}
