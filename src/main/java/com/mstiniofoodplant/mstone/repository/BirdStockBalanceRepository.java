package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.model.BirdStockBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BirdStockBalanceRepository extends JpaRepository<BirdStockBalance, UUID> {
    Optional<BirdStockBalance> findByProductIdAndLocationId(UUID productId, UUID locationId);
    List<BirdStockBalance> findByProductStockCategory(BirdStockCategory category);
    List<BirdStockBalance> findByLocationId(UUID locationId);
    List<BirdStockBalance> findByProductId(UUID productId);
}
