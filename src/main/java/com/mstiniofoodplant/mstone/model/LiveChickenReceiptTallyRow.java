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
@Table(name = "live_chicken_receipt_tally_rows")
public class LiveChickenReceiptTallyRow {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id", nullable = false)
    private LiveChickenReceipt receipt;

    @Column(name = "row_order", nullable = false)
    private Integer rowOrder;

    @Column(name = "column_group", nullable = false)
    private Integer columnGroup = 1;

    @Column(name = "coops_count", nullable = false)
    private Integer coopsCount = 0;

    @Column(name = "coops_carried_down", nullable = false)
    private Boolean coopsCarriedDown = false;

    @Column(name = "heads_count", nullable = false)
    private Integer headsCount = 0;

    @Column(name = "gross_weight_kg", precision = 12, scale = 2, nullable = false)
    private BigDecimal grossWeightKg = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public LiveChickenReceiptTallyRow() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (columnGroup == null) columnGroup = 1;
        if (coopsCount == null) coopsCount = 0;
        if (coopsCarriedDown == null) coopsCarriedDown = false;
        if (headsCount == null) headsCount = 0;
        if (grossWeightKg == null) grossWeightKg = BigDecimal.ZERO;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public LiveChickenReceipt getReceipt() { return receipt; }
    public void setReceipt(LiveChickenReceipt receipt) { this.receipt = receipt; }
    public Integer getRowOrder() { return rowOrder; }
    public void setRowOrder(Integer rowOrder) { this.rowOrder = rowOrder; }
    public Integer getColumnGroup() { return columnGroup; }
    public void setColumnGroup(Integer columnGroup) { this.columnGroup = columnGroup; }
    public Integer getCoopsCount() { return coopsCount; }
    public void setCoopsCount(Integer coopsCount) { this.coopsCount = coopsCount; }
    public Boolean getCoopsCarriedDown() { return coopsCarriedDown; }
    public void setCoopsCarriedDown(Boolean coopsCarriedDown) { this.coopsCarriedDown = coopsCarriedDown; }
    public Integer getHeadsCount() { return headsCount; }
    public void setHeadsCount(Integer headsCount) { this.headsCount = headsCount; }
    public BigDecimal getGrossWeightKg() { return grossWeightKg; }
    public void setGrossWeightKg(BigDecimal grossWeightKg) { this.grossWeightKg = grossWeightKg; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
