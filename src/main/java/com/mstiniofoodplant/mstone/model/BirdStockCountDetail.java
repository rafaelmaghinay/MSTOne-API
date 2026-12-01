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
@Table(name = "bird_stock_count_details")
public class BirdStockCountDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "count_id", nullable = false)
    private BirdStockCount count;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private BirdStockProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private BirdStockLocation location;

    @Column(name = "system_heads", nullable = false)
    private Integer systemHeads = 0;

    @Column(name = "system_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal systemWeightKg = BigDecimal.ZERO;

    @Column(name = "counted_heads", nullable = false)
    private Integer countedHeads = 0;

    @Column(name = "counted_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal countedWeightKg = BigDecimal.ZERO;

    @Column(name = "variance_heads", nullable = false)
    private Integer varianceHeads = 0;

    @Column(name = "variance_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal varianceWeightKg = BigDecimal.ZERO;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public BirdStockCountDetail() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (systemHeads == null) systemHeads = 0;
        if (systemWeightKg == null) systemWeightKg = BigDecimal.ZERO;
        if (countedHeads == null) countedHeads = 0;
        if (countedWeightKg == null) countedWeightKg = BigDecimal.ZERO;
        if (varianceHeads == null) varianceHeads = 0;
        if (varianceWeightKg == null) varianceWeightKg = BigDecimal.ZERO;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public BirdStockCount getCount() { return count; }
    public void setCount(BirdStockCount count) { this.count = count; }

    public BirdStockProduct getProduct() { return product; }
    public void setProduct(BirdStockProduct product) { this.product = product; }

    public BirdStockLocation getLocation() { return location; }
    public void setLocation(BirdStockLocation location) { this.location = location; }

    public Integer getSystemHeads() { return systemHeads; }
    public void setSystemHeads(Integer systemHeads) { this.systemHeads = systemHeads; }

    public BigDecimal getSystemWeightKg() { return systemWeightKg; }
    public void setSystemWeightKg(BigDecimal systemWeightKg) { this.systemWeightKg = systemWeightKg; }

    public Integer getCountedHeads() { return countedHeads; }
    public void setCountedHeads(Integer countedHeads) { this.countedHeads = countedHeads; }

    public BigDecimal getCountedWeightKg() { return countedWeightKg; }
    public void setCountedWeightKg(BigDecimal countedWeightKg) { this.countedWeightKg = countedWeightKg; }

    public Integer getVarianceHeads() { return varianceHeads; }
    public void setVarianceHeads(Integer varianceHeads) { this.varianceHeads = varianceHeads; }

    public BigDecimal getVarianceWeightKg() { return varianceWeightKg; }
    public void setVarianceWeightKg(BigDecimal varianceWeightKg) { this.varianceWeightKg = varianceWeightKg; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
