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
@Table(name = "production_fcc_recovery_details")
public class ProductionFccRecoveryDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspection_id", nullable = false)
    private ProductionQaInspection inspection;

    @Column(name = "part_name", length = 100, nullable = false)
    private String partName;

    @Column(name = "weight_kg", precision = 10, scale = 3, nullable = false)
    private BigDecimal weightKg;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ProductionFccRecoveryDetail() {
    }

    public ProductionFccRecoveryDetail(String partName, BigDecimal weightKg, String remarks) {
        this.partName = partName;
        this.weightKg = weightKg;
        this.remarks = remarks;
    }

    public ProductionFccRecoveryDetail(ProductionQaInspection inspection, String partName, BigDecimal weightKg, String remarks) {
        this.inspection = inspection;
        this.partName = partName;
        this.weightKg = weightKg;
        this.remarks = remarks;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ProductionQaInspection getInspection() {
        return inspection;
    }

    public void setInspection(ProductionQaInspection inspection) {
        this.inspection = inspection;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
