package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ItemCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemCategoryRepository extends JpaRepository<ItemCategory, UUID> {
    Optional<ItemCategory> findByCategoryCodeIgnoreCase(String categoryCode);
    boolean existsByCategoryCodeIgnoreCase(String categoryCode);
    List<ItemCategory> findAllByIsActiveOrderByCategoryNameAsc(Boolean isActive);
    List<ItemCategory> findAllByOrderByCategoryNameAsc();
}
