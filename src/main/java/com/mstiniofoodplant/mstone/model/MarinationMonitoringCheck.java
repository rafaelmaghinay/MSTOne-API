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
@Table(name = "marination_monitoring_checks")
public class MarinationMonitoringCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private MarinationBatch batch;

    @Column(name = "check_type", length = 50, nullable = false)
    private String checkType = "HOLDING_ROOM_TEMP";

    @Column(name = "holding_room_temp_c", precision = 5, scale = 2)
    private BigDecimal holdingRoomTempC;

    @Column(name = "product_core_temp_c", precision = 5, scale = 2)
    private BigDecimal productCoreTempC;

    @Column(name = "is_within_spec", nullable = false)
    private Boolean isWithinSpec = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checked_by")
    private Employees checkedBy;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public MarinationMonitoringCheck() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (checkedAt == null) checkedAt = LocalDateTime.now();
        if (checkType == null || checkType.isBlank()) checkType = "HOLDING_ROOM_TEMP";
        if (isWithinSpec == null) isWithinSpec = true;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public MarinationBatch getBatch() { return batch; }
    public void setBatch(MarinationBatch batch) { this.batch = batch; }

    public String getCheckType() { return checkType; }
    public void setCheckType(String checkType) { this.checkType = checkType; }

    public BigDecimal getHoldingRoomTempC() { return holdingRoomTempC; }
    public void setHoldingRoomTempC(BigDecimal holdingRoomTempC) { this.holdingRoomTempC = holdingRoomTempC; }

    public BigDecimal getProductCoreTempC() { return productCoreTempC; }
    public void setProductCoreTempC(BigDecimal productCoreTempC) { this.productCoreTempC = productCoreTempC; }

    public Boolean getIsWithinSpec() { return isWithinSpec; }
    public void setIsWithinSpec(Boolean isWithinSpec) { this.isWithinSpec = isWithinSpec; }

    public Employees getCheckedBy() { return checkedBy; }
    public void setCheckedBy(Employees checkedBy) { this.checkedBy = checkedBy; }

    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
