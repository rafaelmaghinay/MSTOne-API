package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExecutiveDailyTrendDto {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private int orderCount;
    private int targetHeads;
    private int processedHeads;
    private double targetAchievementRate;

    private BigDecimal liveWeightProcessedKg;
    private BigDecimal dressedWeightKg;
    private BigDecimal dressingYieldPercent;
    private BigDecimal saleableProductYieldPercent;

    private int downtimeIncidents;
    private int downtimeMinutes;

    private int fcbHeads;
    private int fccHeads;
    private int fullyCondemnedHeads;
    private double fcbRatePercent;
    private double fccRatePercent;
    private double condemnationRatePercent;

    public ExecutiveDailyTrendDto() {
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }

    public int getTargetHeads() {
        return targetHeads;
    }

    public void setTargetHeads(int targetHeads) {
        this.targetHeads = targetHeads;
    }

    public int getProcessedHeads() {
        return processedHeads;
    }

    public void setProcessedHeads(int processedHeads) {
        this.processedHeads = processedHeads;
    }

    public double getTargetAchievementRate() {
        return targetAchievementRate;
    }

    public void setTargetAchievementRate(double targetAchievementRate) {
        this.targetAchievementRate = targetAchievementRate;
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

    public int getDowntimeIncidents() {
        return downtimeIncidents;
    }

    public void setDowntimeIncidents(int downtimeIncidents) {
        this.downtimeIncidents = downtimeIncidents;
    }

    public int getDowntimeMinutes() {
        return downtimeMinutes;
    }

    public void setDowntimeMinutes(int downtimeMinutes) {
        this.downtimeMinutes = downtimeMinutes;
    }

    public int getFcbHeads() {
        return fcbHeads;
    }

    public void setFcbHeads(int fcbHeads) {
        this.fcbHeads = fcbHeads;
    }

    public int getFccHeads() {
        return fccHeads;
    }

    public void setFccHeads(int fccHeads) {
        this.fccHeads = fccHeads;
    }

    public int getFullyCondemnedHeads() {
        return fullyCondemnedHeads;
    }

    public void setFullyCondemnedHeads(int fullyCondemnedHeads) {
        this.fullyCondemnedHeads = fullyCondemnedHeads;
    }

    public double getFcbRatePercent() {
        return fcbRatePercent;
    }

    public void setFcbRatePercent(double fcbRatePercent) {
        this.fcbRatePercent = fcbRatePercent;
    }

    public double getFccRatePercent() {
        return fccRatePercent;
    }

    public void setFccRatePercent(double fccRatePercent) {
        this.fccRatePercent = fccRatePercent;
    }

    public double getCondemnationRatePercent() {
        return condemnationRatePercent;
    }

    public void setCondemnationRatePercent(double condemnationRatePercent) {
        this.condemnationRatePercent = condemnationRatePercent;
    }
}
