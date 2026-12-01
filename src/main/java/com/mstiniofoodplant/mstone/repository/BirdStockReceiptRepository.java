package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.BirdStockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptType;
import com.mstiniofoodplant.mstone.model.BirdStockReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface BirdStockReceiptRepository extends JpaRepository<BirdStockReceipt, UUID> {
    List<BirdStockReceipt> findAllByOrderByInitiatedAtDesc();
    List<BirdStockReceipt> findByStatusOrderByInitiatedAtDesc(BirdStockReceiptStatus status);
    List<BirdStockReceipt> findByReceiptTypeOrderByInitiatedAtDesc(BirdStockReceiptType type);
    List<BirdStockReceipt> findByProductionOrderId(UUID productionOrderId);
    List<BirdStockReceipt> findByHasDiscrepancyTrueOrderByConfirmedAtDesc();
    List<BirdStockReceipt> findByReceiptDateBetweenOrderByReceiptDateDescInitiatedAtDesc(LocalDate start, LocalDate end);
    boolean existsByProductionOrderIdAndStatusIn(UUID productionOrderId, List<BirdStockReceiptStatus> statuses);
    boolean existsByDeliveryReferenceIgnoreCaseAndStatusNot(String deliveryReference, BirdStockReceiptStatus status);

    @Query("SELECT r.receiptNumber FROM BirdStockReceipt r WHERE r.receiptNumber LIKE CONCAT(:prefix, '%') ORDER BY r.receiptNumber DESC")
    List<String> findTopReceiptNumbersByPrefix(@Param("prefix") String prefix);
}
