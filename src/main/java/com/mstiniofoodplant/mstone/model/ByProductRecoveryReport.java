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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "by_product_recovery_reports")
public class ByProductRecoveryReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "report_number", length = 50, nullable = false, unique = true)
    private String reportNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false, unique = true)
    private ProductionOrder productionOrder;

    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    @Column(name = "total_net_live_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal totalNetLiveWeightKg = BigDecimal.ZERO;

    @Column(name = "total_by_product_kilos", precision = 12, scale = 3, nullable = false)
    private BigDecimal totalByProductKilos = BigDecimal.ZERO;

    @Column(name = "total_recovery_percent", precision = 7, scale = 2, nullable = false)
    private BigDecimal totalRecoveryPercent = BigDecimal.ZERO;

    @Column(name = "prepared_by_name", length = 150)
    private String preparedByName;

    @Column(name = "verified_by_name", length = 150)
    private String verifiedByName;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private Employees recordedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ByProductRecoveryReport() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
        if (totalNetLiveWeightKg == null) totalNetLiveWeightKg = BigDecimal.ZERO;
        if (totalByProductKilos == null) totalByProductKilos = BigDecimal.ZERO;
        if (totalRecoveryPercent == null) totalRecoveryPercent = BigDecimal.ZERO;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getReportNumber() { return reportNumber; }
    public void setReportNumber(String reportNumber) { this.reportNumber = reportNumber; }

    public ProductionOrder getProductionOrder() { return productionOrder; }
    public void setProductionOrder(ProductionOrder productionOrder) { this.productionOrder = productionOrder; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public BigDecimal getTotalNetLiveWeightKg() { return totalNetLiveWeightKg; }
    public void setTotalNetLiveWeightKg(BigDecimal totalNetLiveWeightKg) { this.totalNetLiveWeightKg = totalNetLiveWeightKg; }

    public BigDecimal getTotalByProductKilos() { return totalByProductKilos; }
    public void setTotalByProductKilos(BigDecimal totalByProductKilos) { this.totalByProductKilos = totalByProductKilos; }

    public BigDecimal getTotalRecoveryPercent() { return totalRecoveryPercent; }
    public void setTotalRecoveryPercent(BigDecimal totalRecoveryPercent) { this.totalRecoveryPercent = totalRecoveryPercent; }

    public String getPreparedByName() { return preparedByName; }
    public void setPreparedByName(String preparedByName) { this.preparedByName = preparedByName; }

    public String getVerifiedByName() { return verifiedByName; }
    public void setVerifiedByName(String verifiedByName) { this.verifiedByName = verifiedByName; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Employees getRecordedBy() { return recordedBy; }
    public void setRecordedBy(Employees recordedBy) { this.recordedBy = recordedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
