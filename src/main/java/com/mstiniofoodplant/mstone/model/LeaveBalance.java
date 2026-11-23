package com.mstiniofoodplant.mstone.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "leave_balances",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "leave_balances_unique_year",
            columnNames = {"employee_id", "leave_type_id", "leave_year"}
        )
    }
)
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employees employee;

    @ManyToOne(optional = false)
    @JoinColumn(name = "leave_type_id", nullable = false)
    private LeaveType leaveType;

    @Column(name = "leave_year", nullable = false)
    private Integer leaveYear;

    @Column(name = "entitled_days", precision = 5, scale = 2, nullable = false)
    private BigDecimal entitledDays = BigDecimal.ZERO;

    @Column(name = "used_days", precision = 5, scale = 2, nullable = false)
    private BigDecimal usedDays = BigDecimal.ZERO;

    @Column(name = "reserved_days", precision = 5, scale = 2, nullable = false)
    private BigDecimal reservedDays = BigDecimal.ZERO;

    @Column(name = "adjustment_days", precision = 5, scale = 2, nullable = false)
    private BigDecimal adjustmentDays = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (entitledDays == null) {
            entitledDays = BigDecimal.ZERO;
        }
        if (usedDays == null) {
            usedDays = BigDecimal.ZERO;
        }
        if (reservedDays == null) {
            reservedDays = BigDecimal.ZERO;
        }
        if (adjustmentDays == null) {
            adjustmentDays = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Calculates available leave credits:
     * Available = Entitled + Adjustment - Used - Reserved
     */
    public BigDecimal getAvailableDays() {
        BigDecimal entitled = entitledDays != null ? entitledDays : BigDecimal.ZERO;
        BigDecimal adjustment = adjustmentDays != null ? adjustmentDays : BigDecimal.ZERO;
        BigDecimal used = usedDays != null ? usedDays : BigDecimal.ZERO;
        BigDecimal reserved = reservedDays != null ? reservedDays : BigDecimal.ZERO;

        return entitled.add(adjustment).subtract(used).subtract(reserved);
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

    public UUID getEmployeeId() {
        return employee != null ? employee.getId() : null;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(LeaveType leaveType) {
        this.leaveType = leaveType;
    }

    public UUID getLeaveTypeId() {
        return leaveType != null ? leaveType.getId() : null;
    }

    public Integer getLeaveYear() {
        return leaveYear;
    }

    public void setLeaveYear(Integer leaveYear) {
        this.leaveYear = leaveYear;
    }

    public BigDecimal getEntitledDays() {
        return entitledDays;
    }

    public void setEntitledDays(BigDecimal entitledDays) {
        this.entitledDays = entitledDays;
    }

    public BigDecimal getUsedDays() {
        return usedDays;
    }

    public void setUsedDays(BigDecimal usedDays) {
        this.usedDays = usedDays;
    }

    public BigDecimal getReservedDays() {
        return reservedDays;
    }

    public void setReservedDays(BigDecimal reservedDays) {
        this.reservedDays = reservedDays;
    }

    public BigDecimal getAdjustmentDays() {
        return adjustmentDays;
    }

    public void setAdjustmentDays(BigDecimal adjustmentDays) {
        this.adjustmentDays = adjustmentDays;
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
