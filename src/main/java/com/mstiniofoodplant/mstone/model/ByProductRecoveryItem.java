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
@Table(name = "by_product_recovery_items")
public class ByProductRecoveryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private ByProductRecoveryReport report;

    @Column(name = "sku_order", nullable = false)
    private Integer skuOrder;

    @Column(name = "sku_code", length = 50, nullable = false)
    private String skuCode;

    @Column(name = "sku_label", length = 100, nullable = false)
    private String skuLabel;

    @Column(name = "kilos", precision = 12, scale = 3)
    private BigDecimal kilos;

    @Column(name = "recovery_percent", precision = 7, scale = 2)
    private BigDecimal recoveryPercent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ByProductRecoveryItem() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public ByProductRecoveryReport getReport() { return report; }
    public void setReport(ByProductRecoveryReport report) { this.report = report; }

    public Integer getSkuOrder() { return skuOrder; }
    public void setSkuOrder(Integer skuOrder) { this.skuOrder = skuOrder; }

    public String getSkuCode() { return skuCode; }
    public void setSkuCode(String skuCode) { this.skuCode = skuCode; }

    public String getSkuLabel() { return skuLabel; }
    public void setSkuLabel(String skuLabel) { this.skuLabel = skuLabel; }

    public BigDecimal getKilos() { return kilos; }
    public void setKilos(BigDecimal kilos) { this.kilos = kilos; }

    public BigDecimal getRecoveryPercent() { return recoveryPercent; }
    public void setRecoveryPercent(BigDecimal recoveryPercent) { this.recoveryPercent = recoveryPercent; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
