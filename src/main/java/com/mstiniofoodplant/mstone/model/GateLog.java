package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.GateDirection;
import com.mstiniofoodplant.mstone.enums.GateScanMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "gate_logs")
public class GateLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "client_event_id", unique = true)
    private UUID clientEventId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employees employee;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "direction", length = 10, nullable = false)
    private GateDirection direction;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_used", length = 20, nullable = false)
    private GateScanMode modeUsed = GateScanMode.AUTO;

    @Column(name = "event_timestamp", nullable = false)
    private LocalDateTime eventTimestamp;

    @Column(name = "synced_at", nullable = false)
    private LocalDateTime syncedAt;

    @Column(name = "was_offline", nullable = false)
    private Boolean wasOffline = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scanned_by")
    private Users scannedBy;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "verification_method", length = 20, nullable = false)
    private String verificationMethod = "FACE";

    @Column(name = "match_confidence", precision = 5, scale = 4)
    private BigDecimal matchConfidence;

    @Column(name = "liveness_score", precision = 5, scale = 4)
    private BigDecimal livenessScore;

    @Column(name = "is_manually_adjusted", nullable = false)
    private Boolean isManuallyAdjusted = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adjusted_by")
    private Users adjustedBy;

    @Column(name = "adjustment_reason", columnDefinition = "TEXT")
    private String adjustmentReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public GateLog() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (eventTimestamp == null)
            eventTimestamp = now;
        if (syncedAt == null)
            syncedAt = now;
        if (createdAt == null)
            createdAt = now;
        if (updatedAt == null)
            updatedAt = now;
        if (modeUsed == null)
            modeUsed = GateScanMode.AUTO;
        if (wasOffline == null)
            wasOffline = false;
        if (isManuallyAdjusted == null)
            isManuallyAdjusted = false;
        if (verificationMethod == null || verificationMethod.isBlank()) verificationMethod = "FACE";
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getClientEventId() {
        return clientEventId;
    }

    public void setClientEventId(UUID clientEventId) {
        this.clientEventId = clientEventId;
    }

    public Employees getEmployee() {
        return employee;
    }

    public void setEmployee(Employees employee) {
        this.employee = employee;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public GateDirection getDirection() {
        return direction;
    }

    public void setDirection(GateDirection direction) {
        this.direction = direction;
    }

    public GateScanMode getModeUsed() {
        return modeUsed;
    }

    public void setModeUsed(GateScanMode modeUsed) {
        this.modeUsed = modeUsed;
    }

    public LocalDateTime getEventTimestamp() {
        return eventTimestamp;
    }

    public void setEventTimestamp(LocalDateTime eventTimestamp) {
        this.eventTimestamp = eventTimestamp;
    }

    public LocalDateTime getSyncedAt() {
        return syncedAt;
    }

    public void setSyncedAt(LocalDateTime syncedAt) {
        this.syncedAt = syncedAt;
    }

    public Boolean getWasOffline() {
        return wasOffline;
    }

    public void setWasOffline(Boolean wasOffline) {
        this.wasOffline = wasOffline;
    }

    public Users getScannedBy() {
        return scannedBy;
    }

    public void setScannedBy(Users scannedBy) {
        this.scannedBy = scannedBy;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Boolean getIsManuallyAdjusted() {
        return isManuallyAdjusted;
    }

    public void setIsManuallyAdjusted(Boolean isManuallyAdjusted) {
        this.isManuallyAdjusted = isManuallyAdjusted;
    }

    public Users getAdjustedBy() {
        return adjustedBy;
    }

    public void setAdjustedBy(Users adjustedBy) {
        this.adjustedBy = adjustedBy;
    }

    public String getAdjustmentReason() {
        return adjustmentReason;
    }

    public void setAdjustmentReason(String adjustmentReason) {
        this.adjustmentReason = adjustmentReason;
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
    public String getVerificationMethod() { return verificationMethod; }
    public void setVerificationMethod(String verificationMethod) { this.verificationMethod = verificationMethod; }
    public BigDecimal getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(BigDecimal matchConfidence) { this.matchConfidence = matchConfidence; }
    public BigDecimal getLivenessScore() { return livenessScore; }
    public void setLivenessScore(BigDecimal livenessScore) { this.livenessScore = livenessScore; }
}
