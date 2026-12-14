package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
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
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "production_schedules")
public class ProductionSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "schedule_number", length = 50, nullable = false, unique = true)
    private String scheduleNumber;

    @Column(name = "production_date", nullable = false)
    private LocalDate productionDate;

    @Column(name = "target_heads", nullable = false)
    private Integer targetHeads;

    @Column(name = "planned_start")
    private LocalTime plannedStart;

    @Column(name = "planned_end")
    private LocalTime plannedEnd;

    @Column(name = "production_line", length = 50, nullable = false)
    private String productionLine = "Line 1";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiving_leader_id")
    private Employees receivingLeader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private Employees supervisor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dirty_qa_id")
    private Employees dirtyQa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clean_qa_id")
    private Employees cleanQa;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private ProductionScheduleStatus status = ProductionScheduleStatus.SCHEDULED;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Employees createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ProductionSchedule() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        if (productionLine == null || productionLine.trim().isEmpty()) {
            productionLine = "Line 1";
        }
        if (status == null) {
            status = ProductionScheduleStatus.SCHEDULED;
        }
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

    public String getScheduleNumber() {
        return scheduleNumber;
    }

    public void setScheduleNumber(String scheduleNumber) {
        this.scheduleNumber = scheduleNumber;
    }

    public LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    public Integer getTargetHeads() {
        return targetHeads;
    }

    public void setTargetHeads(Integer targetHeads) {
        this.targetHeads = targetHeads;
    }

    public LocalTime getPlannedStart() {
        return plannedStart;
    }

    public void setPlannedStart(LocalTime plannedStart) {
        this.plannedStart = plannedStart;
    }

    public LocalTime getPlannedEnd() {
        return plannedEnd;
    }

    public void setPlannedEnd(LocalTime plannedEnd) {
        this.plannedEnd = plannedEnd;
    }

    public String getProductionLine() {
        return productionLine;
    }

    public void setProductionLine(String productionLine) {
        this.productionLine = productionLine;
    }

    public Employees getReceivingLeader() {
        return receivingLeader;
    }

    public void setReceivingLeader(Employees receivingLeader) {
        this.receivingLeader = receivingLeader;
    }

    public Employees getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(Employees supervisor) {
        this.supervisor = supervisor;
    }

    public Employees getDirtyQa() {
        return dirtyQa;
    }

    public void setDirtyQa(Employees dirtyQa) {
        this.dirtyQa = dirtyQa;
    }

    public Employees getCleanQa() {
        return cleanQa;
    }

    public void setCleanQa(Employees cleanQa) {
        this.cleanQa = cleanQa;
    }

    public ProductionScheduleStatus getStatus() {
        return status;
    }

    public void setStatus(ProductionScheduleStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Employees getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Employees createdBy) {
        this.createdBy = createdBy;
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
