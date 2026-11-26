package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProductionDowntimeCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductionDowntimeCategoryRepository extends JpaRepository<ProductionDowntimeCategory, UUID> {

    List<ProductionDowntimeCategory> findByIsActiveTrueOrderByDisplayOrderAsc();

    List<ProductionDowntimeCategory> findAllByOrderByDisplayOrderAsc();

    Optional<ProductionDowntimeCategory> findByCategoryCode(String categoryCode);
}
