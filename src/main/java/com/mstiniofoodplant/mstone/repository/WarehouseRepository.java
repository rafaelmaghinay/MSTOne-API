package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {
    Optional<Warehouse> findByWarehouseCodeIgnoreCase(String warehouseCode);
    boolean existsByWarehouseCodeIgnoreCase(String warehouseCode);
    List<Warehouse> findAllByIsActiveOrderByWarehouseNameAsc(Boolean isActive);
    List<Warehouse> findAllByOrderByWarehouseNameAsc();
}
