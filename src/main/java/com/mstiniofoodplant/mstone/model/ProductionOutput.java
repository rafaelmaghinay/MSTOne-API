package com.mstiniofoodplant.mstone.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "production_outputs")
public class ProductionOutput {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "output_number", length = 50, nullable = false, unique = true)
    private String outputNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false, unique = true)
    private ProductionOrder productionOrder;

    @Column(name = "heads_processed", nullable = false)
    private Integer headsProcessed = 0;

    @Column(name = "live_weight_processed_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal liveWeightProcessedKg = BigDecimal.ZERO;

    @Column(name = "dressed_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal dressedWeightKg = BigDecimal.ZERO;

    @Column(name = "regular_whole_heads", nullable = false)
    private Integer regularWholeHeads = 0;

    @Column(name = "regular_whole_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal regularWholeWeightKg = BigDecimal.ZERO;

    @Column(name = "fcb_heads", nullable = false)
    private Integer fcbHeads = 0;

    @Column(name = "fcb_weight_kg", precision = 12, scale = 3)
    private BigDecimal fcbWeightKg = BigDecimal.ZERO;

    @Column(name = "fcc_heads", nullable = false)
    private Integer fccHeads = 0;

    @Column(name = "fcc_recovered_weight_kg", precision = 12, scale = 3)
    private BigDecimal fccRecoveredWeightKg = BigDecimal.ZERO;

    @Column(name = "fcc_condemned_weight_kg", precision = 12, scale = 3)
    private BigDecimal fccCondemnedWeightKg = BigDecimal.ZERO;

    @Column(name = "fully_condemned_heads", nullable = false)
    private Integer fullyCondemnedHeads = 0;

    @Column(name = "fully_condemned_weight_kg", precision = 12, scale = 3)
    private BigDecimal fullyCondemnedWeightKg = BigDecimal.ZERO;

    @Column(name = "dressing_yield_percent", precision = 6, scale = 2, nullable = false)
    private BigDecimal dressingYieldPercent = BigDecimal.ZERO;

    @Column(name = "saleable_product_yield_percent", precision = 6, scale = 2, nullable = false)
    private BigDecimal saleableProductYieldPercent = BigDecimal.ZERO;

    @Column(name = "is_reconciled", nullable = false)
    private Boolean isReconciled = false;

    @Column(name = "reconciliation_variance_heads", nullable = false)
    private Integer reconciliationVarianceHeads = 0;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private Employees recordedBy;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ProductionOutput() {
    }

    /**
     * Recalculates regular whole weight, dressing yield, saleable yield, and head reconciliation variance.
     * Regular Whole Weight = Total Dressed Chicken Weight - FCB Whole Weight - FCC Recovered Weight.
     */
    public void recalculateYieldsAndReconciliation() {
        int hp = (headsProcessed != null) ? headsProcessed : 0;
        int regHeads = (regularWholeHeads != null) ? regularWholeHeads : 0;
        int fcbH = (fcbHeads != null) ? fcbHeads : 0;
        int fccH = (fccHeads != null) ? fccHeads : 0;
        int condH = (fullyCondemnedHeads != null) ? fullyCondemnedHeads : 0;

        int totalClassifiedHeads = regHeads + fcbH + fccH + condH;
        this.reconciliationVarianceHeads = hp - totalClassifiedHeads;
        this.isReconciled = (this.reconciliationVarianceHeads == 0);

        BigDecimal liveWt = (liveWeightProcessedKg != null) ? liveWeightProcessedKg : BigDecimal.ZERO;
        BigDecimal dressedWt = (dressedWeightKg != null) ? dressedWeightKg : BigDecimal.ZERO;
        BigDecimal fcbWt = (fcbWeightKg != null) ? fcbWeightKg : BigDecimal.ZERO;
        BigDecimal fccRecWt = (fccRecoveredWeightKg != null) ? fccRecoveredWeightKg : BigDecimal.ZERO;

        // Regular Whole Weight = Total Dressed Chicken Weight - FCB Whole Weight - FCC Recovered Weight
        BigDecimal computedRegWt = dressedWt.subtract(fcbWt).subtract(fccRecWt);
        this.regularWholeWeightKg = computedRegWt.compareTo(BigDecimal.ZERO) > 0
                ? computedRegWt.setScale(3, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        BigDecimal regWt = this.regularWholeWeightKg;

        if (liveWt.compareTo(BigDecimal.ZERO) > 0) {
            // Dressing Yield = (Dressed Weight / Live Weight) * 100
            this.dressingYieldPercent = dressedWt.multiply(BigDecimal.valueOf(100))
                    .divide(liveWt, 2, RoundingMode.HALF_UP);

            // Saleable Product Yield = ((Regular Whole Weight + FCB Weight + FCC Recovered Weight) / Live Weight) * 100
            BigDecimal saleableWeight = regWt.add(fcbWt).add(fccRecWt);
            this.saleableProductYieldPercent = saleableWeight.multiply(BigDecimal.valueOf(100))
                    .divide(liveWt, 2, RoundingMode.HALF_UP);
        } else {
            this.dressingYieldPercent = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            this.saleableProductYieldPercent = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        if (recordedAt == null) {
            recordedAt = LocalDateTime.now();
        }
        recalculateYieldsAndReconciliation();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        recalculateYieldsAndReconciliation();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getOutputNumber() {
        return outputNumber;
    }

    public void setOutputNumber(String outputNumber) {
        this.outputNumber = outputNumber;
    }

    public ProductionOrder getProductionOrder() {
        return productionOrder;
    }

    public void setProductionOrder(ProductionOrder productionOrder) {
        this.productionOrder = productionOrder;
    }

    public Integer getHeadsProcessed() {
        return headsProcessed;
    }

    public void setHeadsProcessed(Integer headsProcessed) {
        this.headsProcessed = headsProcessed;
    }

    public BigDecimal getLiveWeightProcessedKg() {
        return liveWeightProcessedKg;
    }

    public void setLiveWeightProcessedKg(BigDecimal liveWeightProcessedKg) {
        this.liveWeightProcessedKg = liveWeightProcessedKg;
    }

    public BigDecimal getDressedWeightKg() {
        return dressedWeightKg;
    }

    public void setDressedWeightKg(BigDecimal dressedWeightKg) {
        this.dressedWeightKg = dressedWeightKg;
    }

    public Integer getRegularWholeHeads() {
        return regularWholeHeads;
    }

    public void setRegularWholeHeads(Integer regularWholeHeads) {
        this.regularWholeHeads = regularWholeHeads;
    }

    public BigDecimal getRegularWholeWeightKg() {
        return regularWholeWeightKg;
    }

    public void setRegularWholeWeightKg(BigDecimal regularWholeWeightKg) {
        this.regularWholeWeightKg = regularWholeWeightKg;
    }

    public Integer getFcbHeads() {
        return fcbHeads;
    }

    public void setFcbHeads(Integer fcbHeads) {
        this.fcbHeads = fcbHeads;
    }

    public BigDecimal getFcbWeightKg() {
        return fcbWeightKg;
    }

    public void setFcbWeightKg(BigDecimal fcbWeightKg) {
        this.fcbWeightKg = fcbWeightKg;
    }

    public Integer getFccHeads() {
        return fccHeads;
    }

    public void setFccHeads(Integer fccHeads) {
        this.fccHeads = fccHeads;
    }

    public BigDecimal getFccRecoveredWeightKg() {
        return fccRecoveredWeightKg;
    }

    public void setFccRecoveredWeightKg(BigDecimal fccRecoveredWeightKg) {
        this.fccRecoveredWeightKg = fccRecoveredWeightKg;
    }

    public BigDecimal getFccCondemnedWeightKg() {
        return fccCondemnedWeightKg;
    }

    public void setFccCondemnedWeightKg(BigDecimal fccCondemnedWeightKg) {
        this.fccCondemnedWeightKg = fccCondemnedWeightKg;
    }

    public Integer getFullyCondemnedHeads() {
        return fullyCondemnedHeads;
    }

    public void setFullyCondemnedHeads(Integer fullyCondemnedHeads) {
        this.fullyCondemnedHeads = fullyCondemnedHeads;
    }

    public BigDecimal getFullyCondemnedWeightKg() {
        return fullyCondemnedWeightKg;
    }

    public void setFullyCondemnedWeightKg(BigDecimal fullyCondemnedWeightKg) {
        this.fullyCondemnedWeightKg = fullyCondemnedWeightKg;
    }

    public BigDecimal getDressingYieldPercent() {
        return dressingYieldPercent;
    }

    public void setDressingYieldPercent(BigDecimal dressingYieldPercent) {
        this.dressingYieldPercent = dressingYieldPercent;
    }

    public BigDecimal getSaleableProductYieldPercent() {
        return saleableProductYieldPercent;
    }

    public void setSaleableProductYieldPercent(BigDecimal saleableProductYieldPercent) {
        this.saleableProductYieldPercent = saleableProductYieldPercent;
    }

    public Boolean getIsReconciled() {
        return isReconciled;
    }

    public void setIsReconciled(Boolean isReconciled) {
        this.isReconciled = isReconciled;
    }

    public Integer getReconciliationVarianceHeads() {
        return reconciliationVarianceHeads;
    }

    public void setReconciliationVarianceHeads(Integer reconciliationVarianceHeads) {
        this.reconciliationVarianceHeads = reconciliationVarianceHeads;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Employees getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(Employees recordedBy) {
        this.recordedBy = recordedBy;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
