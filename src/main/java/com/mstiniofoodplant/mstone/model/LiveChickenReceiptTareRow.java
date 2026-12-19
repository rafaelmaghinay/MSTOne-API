package com.mstiniofoodplant.mstone.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "live_chicken_receipt_tare_rows")
public class LiveChickenReceiptTareRow {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id", nullable = false)
    private LiveChickenReceipt receipt;

    @Column(name = "row_order", nullable = false)
    private Integer rowOrder;

    @Column(name = "actual_coop_weight_kg", precision = 12, scale = 2, nullable = false)
    private BigDecimal actualCoopWeightKg = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public LiveChickenReceiptTareRow() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (actualCoopWeightKg == null) actualCoopWeightKg = BigDecimal.ZERO;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public LiveChickenReceipt getReceipt() { return receipt; }
    public void setReceipt(LiveChickenReceipt receipt) { this.receipt = receipt; }
    public Integer getRowOrder() { return rowOrder; }
    public void setRowOrder(Integer rowOrder) { this.rowOrder = rowOrder; }
    public BigDecimal getActualCoopWeightKg() { return actualCoopWeightKg; }
    public void setActualCoopWeightKg(BigDecimal actualCoopWeightKg) { this.actualCoopWeightKg = actualCoopWeightKg; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
