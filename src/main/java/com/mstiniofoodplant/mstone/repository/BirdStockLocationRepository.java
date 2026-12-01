package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;
import com.mstiniofoodplant.mstone.model.BirdStockLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BirdStockLocationRepository extends JpaRepository<BirdStockLocation, UUID> {
    Optional<BirdStockLocation> findByLocationCodeIgnoreCase(String locationCode);
    List<BirdStockLocation> findByIsActiveTrueOrderByLocationTypeAscLocationNameAsc();
    List<BirdStockLocation> findByLocationTypeAndIsActiveTrueOrderByLocationNameAsc(BirdStockLocationType locationType);
    List<BirdStockLocation> findAllByOrderByLocationTypeAscLocationNameAsc();
    boolean existsByLocationCodeIgnoreCase(String locationCode);
}
