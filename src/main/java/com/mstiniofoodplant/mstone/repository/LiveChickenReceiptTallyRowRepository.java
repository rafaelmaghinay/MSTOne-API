package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.LiveChickenReceiptTallyRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LiveChickenReceiptTallyRowRepository extends JpaRepository<LiveChickenReceiptTallyRow, UUID> {
    List<LiveChickenReceiptTallyRow> findByReceiptIdOrderByRowOrderAsc(UUID receiptId);
    void deleteByReceiptId(UUID receiptId);
}
