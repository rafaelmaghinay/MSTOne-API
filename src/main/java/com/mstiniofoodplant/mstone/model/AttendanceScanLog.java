package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.AttendanceScanMode;
import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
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
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "attendance_scan_logs")
public class AttendanceScanLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employees employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attendance_id")
    private DailyAttendance attendance;

    @Enumerated(EnumType.STRING)
    @Column(name = "scan_type", length = 30, nullable = false)
    private AttendanceScanType scanType;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_used", length = 20, nullable = false)
    private AttendanceScanMode modeUsed = AttendanceScanMode.AUTO;

    @Column(name = "scanned_at", nullable = false)
    private LocalDateTime scannedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scanned_by")
    private Users scannedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "gmp_status", length = 20)
    private GmpCheckStatus gmpStatus;

    @Column(name = "gmp_failed_items", columnDefinition = "TEXT")
    private String gmpFailedItems;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "verification_method", length = 20, nullable = false)
    private String verificationMethod = "FACE";

    @Column(name = "match_confidence", precision = 5, scale = 4)
    private BigDecimal matchConfidence;

    @Column(name = "liveness_score", precision = 5, scale = 4)
    private BigDecimal livenessScore;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AttendanceScanLog() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (scannedAt == null) scannedAt = now;
        if (createdAt == null) createdAt = now;
        if (modeUsed == null) modeUsed = AttendanceScanMode.AUTO;
        if (verificationMethod == null || verificationMethod.isBlank()) verificationMethod = "FACE";
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Employees getEmployee() {
        return employee;
    }

    public void setEmployee(Employees employee) {
        this.employee = employee;
    }

    public DailyAttendance getAttendance() {
        return attendance;
    }

    public void setAttendance(DailyAttendance attendance) {
        this.attendance = attendance;
    }

    public AttendanceScanType getScanType() {
        return scanType;
    }

    public void setScanType(AttendanceScanType scanType) {
        this.scanType = scanType;
    }

    public AttendanceScanMode getModeUsed() {
        return modeUsed;
    }

    public void setModeUsed(AttendanceScanMode modeUsed) {
        this.modeUsed = modeUsed;
    }

    public LocalDateTime getScannedAt() {
        return scannedAt;
    }

    public void setScannedAt(LocalDateTime scannedAt) {
        this.scannedAt = scannedAt;
    }

    public Users getScannedBy() {
        return scannedBy;
    }

    public void setScannedBy(Users scannedBy) {
        this.scannedBy = scannedBy;
    }

    public GmpCheckStatus getGmpStatus() {
        return gmpStatus;
    }

    public void setGmpStatus(GmpCheckStatus gmpStatus) {
        this.gmpStatus = gmpStatus;
    }

    public String getGmpFailedItems() {
        return gmpFailedItems;
    }

    public void setGmpFailedItems(String gmpFailedItems) {
        this.gmpFailedItems = gmpFailedItems;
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

    public String getVerificationMethod() {
        return verificationMethod;
    }

    public void setVerificationMethod(String verificationMethod) {
        this.verificationMethod = verificationMethod;
    }

    public BigDecimal getMatchConfidence() {
        return matchConfidence;
    }

    public void setMatchConfidence(BigDecimal matchConfidence) {
        this.matchConfidence = matchConfidence;
    }

    public BigDecimal getLivenessScore() {
        return livenessScore;
    }

    public void setLivenessScore(BigDecimal livenessScore) {
        this.livenessScore = livenessScore;
    }
}
