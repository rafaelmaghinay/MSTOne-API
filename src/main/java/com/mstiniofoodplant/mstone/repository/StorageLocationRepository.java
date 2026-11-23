package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.StorageLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StorageLocationRepository extends JpaRepository<StorageLocation, UUID> {
    Optional<StorageLocation> findByLocationCodeIgnoreCase(String locationCode);
    boolean existsByLocationCodeIgnoreCase(String locationCode);
    List<StorageLocation> findAllByWarehouseId(UUID warehouseId);
    List<StorageLocation> findAllByWarehouseIdAndIsActive(UUID warehouseId, Boolean isActive);
    List<StorageLocation> findAllByIsActiveOrderByLocationNameAsc(Boolean isActive);
    List<StorageLocation> findAllByOrderByLocationNameAsc();
}
