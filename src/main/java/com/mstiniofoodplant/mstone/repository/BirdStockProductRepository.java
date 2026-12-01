package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.model.BirdStockProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BirdStockProductRepository extends JpaRepository<BirdStockProduct, UUID> {
    Optional<BirdStockProduct> findByProductCodeIgnoreCase(String productCode);
    Optional<BirdStockProduct> findFirstByClassificationIgnoreCaseAndIsActiveTrue(String classification);
    List<BirdStockProduct> findByIsActiveTrueOrderByStockCategoryAscProductNameAsc();
    List<BirdStockProduct> findByStockCategoryAndIsActiveTrueOrderByProductNameAsc(BirdStockCategory category);
    List<BirdStockProduct> findAllByOrderByStockCategoryAscProductNameAsc();
    boolean existsByProductCodeIgnoreCase(String productCode);
}
