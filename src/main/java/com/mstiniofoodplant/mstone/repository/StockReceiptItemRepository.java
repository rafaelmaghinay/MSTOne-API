package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.StockReceiptItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StockReceiptItemRepository extends JpaRepository<StockReceiptItem, UUID> {
    List<StockReceiptItem> findAllByStockReceiptId(UUID stockReceiptId);
    List<StockReceiptItem> findAllByItemId(UUID itemId);
}
