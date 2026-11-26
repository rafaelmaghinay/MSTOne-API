package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProductionOrderReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductionOrderReviewRepository extends JpaRepository<ProductionOrderReview, UUID> {

    List<ProductionOrderReview> findByProductionOrderIdOrderByReviewedAtDesc(UUID productionOrderId);
}
