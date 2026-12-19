package com.mstiniofoodplant.mstone.dto.production.byproduct;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ByProductReportResponse {

    private UUID id;
    private String reportNumber;
    private UUID productionOrderId;
    private String productionOrderNumber;
    private String orderStatus;
    private LocalDate reportDate;
    private BigDecimal totalNetLiveWeightKg;
    private BigDecimal orderReceiptsNetLiveWeightKg;
    private int truckCount;
    private BigDecimal totalByProductKilos;
    private BigDecimal totalRecoveryPercent;
    private String preparedByName;
    private String verifiedByName;
    private String remarks;
    private UUID recordedById;
    private String recordedByName;
    private List<ByProductItemDto> items = List.of();

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getReportNumber() { return reportNumber; }
    public void setReportNumber(String reportNumber) { this.reportNumber = reportNumber; }

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }

    public String getProductionOrderNumber() { return productionOrderNumber; }
    public void setProductionOrderNumber(String productionOrderNumber) { this.productionOrderNumber = productionOrderNumber; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public BigDecimal getTotalNetLiveWeightKg() { return totalNetLiveWeightKg; }
    public void setTotalNetLiveWeightKg(BigDecimal totalNetLiveWeightKg) { this.totalNetLiveWeightKg = totalNetLiveWeightKg; }

    public BigDecimal getOrderReceiptsNetLiveWeightKg() { return orderReceiptsNetLiveWeightKg; }
    public void setOrderReceiptsNetLiveWeightKg(BigDecimal orderReceiptsNetLiveWeightKg) { this.orderReceiptsNetLiveWeightKg = orderReceiptsNetLiveWeightKg; }

    public int getTruckCount() { return truckCount; }
    public void setTruckCount(int truckCount) { this.truckCount = truckCount; }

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

    public UUID getRecordedById() { return recordedById; }
    public void setRecordedById(UUID recordedById) { this.recordedById = recordedById; }

    public String getRecordedByName() { return recordedByName; }
    public void setRecordedByName(String recordedByName) { this.recordedByName = recordedByName; }

    public List<ByProductItemDto> getItems() { return items; }
    public void setItems(List<ByProductItemDto> items) { this.items = items; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
