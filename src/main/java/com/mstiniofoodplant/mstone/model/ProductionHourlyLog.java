package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.HourlyLogStatus;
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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Entity
@Table(name = "production_hourly_logs")
public class ProductionHourlyLog {

    public static final int DEFAULT_HOURLY_RATED_CAPACITY = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    @Column(name = "time_slot_label", length = 50)
    private String timeSlotLabel;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "target_heads", nullable = false)
    private Integer targetHeads = DEFAULT_HOURLY_RATED_CAPACITY;

    @Column(name = "actual_heads", nullable = false)
    private Integer actualHeads = 0;

    @Column(name = "variance_heads", nullable = false)
    private Integer varianceHeads = 0;

    @Column(name = "variance_percentage", precision = 6, scale = 2)
    private BigDecimal variancePercentage;

    @Column(name = "target_achievement_rate", precision = 6, scale = 2)
    private BigDecimal targetAchievementRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private HourlyLogStatus status = HourlyLogStatus.RECORDED;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private Employees recordedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ProductionHourlyLog() {
    }

    /**
     * Calculates variance heads, variance percentage, and target achievement rate.
     */
    public void recalculateMetrics() {
        if (targetHeads == null) {
            targetHeads = (status == HourlyLogStatus.BREAK) ? 0 : DEFAULT_HOURLY_RATED_CAPACITY;
        }
        if (actualHeads == null) {
            actualHeads = 0;
        }

        this.varianceHeads = actualHeads - targetHeads;

        if (targetHeads > 0) {
            double varPct = ((double) (actualHeads - targetHeads) / targetHeads) * 100.0;
            this.variancePercentage = BigDecimal.valueOf(varPct).setScale(2, RoundingMode.HALF_UP);

            double achieveRate = ((double) actualHeads / targetHeads) * 100.0;
            this.targetAchievementRate = BigDecimal.valueOf(achieveRate).setScale(2, RoundingMode.HALF_UP);
        } else {
            this.variancePercentage = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            this.targetAchievementRate = (actualHeads > 0)
                    ? BigDecimal.valueOf(100.00).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        if (timeSlotLabel == null || timeSlotLabel.trim().isEmpty()) {
            if (startTime != null && endTime != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
                this.timeSlotLabel = startTime.format(fmt) + " - " + endTime.format(fmt);
            }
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
        recalculateMetrics();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        recalculateMetrics();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ProductionOrder getProductionOrder() {
        return productionOrder;
    }

    public void setProductionOrder(ProductionOrder productionOrder) {
        this.productionOrder = productionOrder;
    }

    public String getTimeSlotLabel() {
        return timeSlotLabel;
    }

    public void setTimeSlotLabel(String timeSlotLabel) {
        this.timeSlotLabel = timeSlotLabel;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Integer getTargetHeads() {
        return targetHeads;
    }

    public void setTargetHeads(Integer targetHeads) {
        this.targetHeads = targetHeads;
    }

    public Integer getActualHeads() {
        return actualHeads;
    }

    public void setActualHeads(Integer actualHeads) {
        this.actualHeads = actualHeads;
    }

    public Integer getVarianceHeads() {
        return varianceHeads;
    }

    public void setVarianceHeads(Integer varianceHeads) {
        this.varianceHeads = varianceHeads;
    }

    public BigDecimal getVariancePercentage() {
        return variancePercentage;
    }

    public void setVariancePercentage(BigDecimal variancePercentage) {
        this.variancePercentage = variancePercentage;
    }

    public BigDecimal getTargetAchievementRate() {
        return targetAchievementRate;
    }

    public void setTargetAchievementRate(BigDecimal targetAchievementRate) {
        this.targetAchievementRate = targetAchievementRate;
    }

    public HourlyLogStatus getStatus() {
        return status;
    }

    public void setStatus(HourlyLogStatus status) {
        this.status = status;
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
