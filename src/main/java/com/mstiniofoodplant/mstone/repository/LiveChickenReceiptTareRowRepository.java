package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.LiveChickenReceiptTareRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LiveChickenReceiptTareRowRepository extends JpaRepository<LiveChickenReceiptTareRow, UUID> {
    List<LiveChickenReceiptTareRow> findByReceiptIdOrderByRowOrderAsc(UUID receiptId);
    void deleteByReceiptId(UUID receiptId);
}
