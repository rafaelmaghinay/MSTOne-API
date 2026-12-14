package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.ProductionArea;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStation;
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

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "production_schedule_assignments")
public class ProductionScheduleAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private ProductionSchedule schedule;

    @Enumerated(EnumType.STRING)
    @Column(name = "area", length = 30, nullable = false)
    private ProductionArea area;

    @Enumerated(EnumType.STRING)
    @Column(name = "station", length = 50, nullable = false)
    private ProductionScheduleStation station;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employees employee;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ProductionScheduleAssignment() {
    }

    public ProductionScheduleAssignment(ProductionSchedule schedule, ProductionScheduleStation station, Employees employee) {
        this.schedule = schedule;
        this.station = station;
        this.area = station != null ? station.getArea() : null;
        this.employee = employee;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        if (area == null && station != null) {
            area = station.getArea();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (station != null) {
            area = station.getArea();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ProductionSchedule getSchedule() {
        return schedule;
    }

    public void setSchedule(ProductionSchedule schedule) {
        this.schedule = schedule;
    }

    public ProductionArea getArea() {
        return area;
    }

    public void setArea(ProductionArea area) {
        this.area = area;
    }

    public ProductionScheduleStation getStation() {
        return station;
    }

    public void setStation(ProductionScheduleStation station) {
        this.station = station;
        if (station != null) {
            this.area = station.getArea();
        }
    }

    public Employees getEmployee() {
        return employee;
    }

    public void setEmployee(Employees employee) {
        this.employee = employee;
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
