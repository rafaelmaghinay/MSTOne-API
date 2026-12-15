package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "daily_attendances")
public class DailyAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employees employee;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "time_in", nullable = false)
    private LocalDateTime timeIn;

    @Column(name = "time_out")
    private LocalDateTime timeOut;

    @Column(name = "total_break_minutes", nullable = false)
    private Integer totalBreakMinutes = 0;

    @Column(name = "total_worked_minutes")
    private Integer totalWorkedMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private AttendanceStatus status = AttendanceStatus.PRESENT;

    @Enumerated(EnumType.STRING)
    @Column(name = "gmp_status", length = 20, nullable = false)
    private GmpCheckStatus gmpStatus = GmpCheckStatus.PASSED;

    @Column(name = "gmp_remarks", columnDefinition = "TEXT")
    private String gmpRemarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checked_in_by")
    private Users checkedInBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checked_out_by")
    private Users checkedOutBy;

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

    public DailyAttendance() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (totalBreakMinutes == null) totalBreakMinutes = 0;
        if (status == null) status = AttendanceStatus.PRESENT;
        if (gmpStatus == null) gmpStatus = GmpCheckStatus.PASSED;
        if (isManuallyAdjusted == null) isManuallyAdjusted = false;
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

    public LocalDateTime getTimeIn() {
        return timeIn;
    }

    public void setTimeIn(LocalDateTime timeIn) {
        this.timeIn = timeIn;
    }

    public LocalDateTime getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(LocalDateTime timeOut) {
        this.timeOut = timeOut;
    }

    public Integer getTotalBreakMinutes() {
        return totalBreakMinutes;
    }

    public void setTotalBreakMinutes(Integer totalBreakMinutes) {
        this.totalBreakMinutes = totalBreakMinutes;
    }

    public Integer getTotalWorkedMinutes() {
        return totalWorkedMinutes;
    }

    public void setTotalWorkedMinutes(Integer totalWorkedMinutes) {
        this.totalWorkedMinutes = totalWorkedMinutes;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public GmpCheckStatus getGmpStatus() {
        return gmpStatus;
    }

    public void setGmpStatus(GmpCheckStatus gmpStatus) {
        this.gmpStatus = gmpStatus;
    }

    public String getGmpRemarks() {
        return gmpRemarks;
    }

    public void setGmpRemarks(String gmpRemarks) {
        this.gmpRemarks = gmpRemarks;
    }

    public Users getCheckedInBy() {
        return checkedInBy;
    }

    public void setCheckedInBy(Users checkedInBy) {
        this.checkedInBy = checkedInBy;
    }

    public Users getCheckedOutBy() {
        return checkedOutBy;
    }

    public void setCheckedOutBy(Users checkedOutBy) {
        this.checkedOutBy = checkedOutBy;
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
}
