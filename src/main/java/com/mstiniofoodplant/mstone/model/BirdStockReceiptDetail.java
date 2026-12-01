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
@Table(name = "bird_stock_receipt_details")
public class BirdStockReceiptDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id", nullable = false)
    private BirdStockReceipt receipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private BirdStockProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private BirdStockLocation location;

    @Column(name = "expected_heads", nullable = false)
    private Integer expectedHeads = 0;

    @Column(name = "expected_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal expectedWeightKg = BigDecimal.ZERO;

    @Column(name = "received_heads", nullable = false)
    private Integer receivedHeads = 0;

    @Column(name = "received_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal receivedWeightKg = BigDecimal.ZERO;

    @Column(name = "variance_heads", nullable = false)
    private Integer varianceHeads = 0;

    @Column(name = "variance_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal varianceWeightKg = BigDecimal.ZERO;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public BirdStockReceiptDetail() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (expectedHeads == null) expectedHeads = 0;
        if (expectedWeightKg == null) expectedWeightKg = BigDecimal.ZERO;
        if (receivedHeads == null) receivedHeads = 0;
        if (receivedWeightKg == null) receivedWeightKg = BigDecimal.ZERO;
        if (varianceHeads == null) varianceHeads = 0;
        if (varianceWeightKg == null) varianceWeightKg = BigDecimal.ZERO;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public BirdStockReceipt getReceipt() { return receipt; }
    public void setReceipt(BirdStockReceipt receipt) { this.receipt = receipt; }

    public BirdStockProduct getProduct() { return product; }
    public void setProduct(BirdStockProduct product) { this.product = product; }

    public BirdStockLocation getLocation() { return location; }
    public void setLocation(BirdStockLocation location) { this.location = location; }

    public Integer getExpectedHeads() { return expectedHeads; }
    public void setExpectedHeads(Integer expectedHeads) { this.expectedHeads = expectedHeads; }

    public BigDecimal getExpectedWeightKg() { return expectedWeightKg; }
    public void setExpectedWeightKg(BigDecimal expectedWeightKg) { this.expectedWeightKg = expectedWeightKg; }

    public Integer getReceivedHeads() { return receivedHeads; }
    public void setReceivedHeads(Integer receivedHeads) { this.receivedHeads = receivedHeads; }

    public BigDecimal getReceivedWeightKg() { return receivedWeightKg; }
    public void setReceivedWeightKg(BigDecimal receivedWeightKg) { this.receivedWeightKg = receivedWeightKg; }

    public Integer getVarianceHeads() { return varianceHeads; }
    public void setVarianceHeads(Integer varianceHeads) { this.varianceHeads = varianceHeads; }

    public BigDecimal getVarianceWeightKg() { return varianceWeightKg; }
    public void setVarianceWeightKg(BigDecimal varianceWeightKg) { this.varianceWeightKg = varianceWeightKg; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
