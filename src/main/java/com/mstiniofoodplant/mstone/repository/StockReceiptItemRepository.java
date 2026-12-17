package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.StockReceiptItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StockReceiptItemRepository extends JpaRepository<StockReceiptItem, UUID> {
    List<StockReceiptItem> findAllByStockReceiptId(UUID stockReceiptId);
    List<StockReceiptItem> findAllByItemId(UUID itemId);

    @Query("SELECT sri.stockReceipt.id, COUNT(sri) FROM StockReceiptItem sri " +
            "WHERE sri.stockReceipt.id IN :receiptIds GROUP BY sri.stockReceipt.id")
    List<Object[]> countItemsByReceiptIds(@Param("receiptIds") List<UUID> receiptIds);
}
