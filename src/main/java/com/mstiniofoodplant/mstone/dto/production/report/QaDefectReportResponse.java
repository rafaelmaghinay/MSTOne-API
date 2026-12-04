package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.dto.production.QaDefectFrequencyDto;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class QaDefectReportResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalInspections;
    private int totalUniqueAffectedHeads;
    private int totalFcbHeads;
    private int totalFccHeads;
    private int totalFullyCondemnedHeads;

    private List<QaDefectFrequencyDto> defectFrequencies = new ArrayList<>();
    private List<QaDefectDetailRow> inspectionRows = new ArrayList<>();

    public QaDefectReportResponse() {
    }

    public static class QaDefectDetailRow {
        private UUID inspectionId;
        private String inspectionNumber;
        private UUID productionOrderId;
        private String orderNumber;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        private QaProductDisposition disposition;
        private int affectedHeads;
        private BigDecimal conveyorSpeed;
        private BigDecimal scalderTemperature;
        private BigDecimal stunnerVoltage;
        private List<String> defectReasonCodes = new ArrayList<>();
        private List<String> defectReasonNames = new ArrayList<>();
        private String inspectedByName;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime inspectedAt;
        private String remarks;

        public QaDefectDetailRow() {
        }

        public UUID getInspectionId() { return inspectionId; }
        public void setInspectionId(UUID inspectionId) { this.inspectionId = inspectionId; }
        public String getInspectionNumber() { return inspectionNumber; }
        public void setInspectionNumber(String inspectionNumber) { this.inspectionNumber = inspectionNumber; }
        public UUID getProductionOrderId() { return productionOrderId; }
        public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
        public QaProductDisposition getDisposition() { return disposition; }
        public void setDisposition(QaProductDisposition disposition) { this.disposition = disposition; }
        public int getAffectedHeads() { return affectedHeads; }
        public void setAffectedHeads(int affectedHeads) { this.affectedHeads = affectedHeads; }
        public BigDecimal getConveyorSpeed() { return conveyorSpeed; }
        public void setConveyorSpeed(BigDecimal conveyorSpeed) { this.conveyorSpeed = conveyorSpeed; }
        public BigDecimal getScalderTemperature() { return scalderTemperature; }
        public void setScalderTemperature(BigDecimal scalderTemperature) { this.scalderTemperature = scalderTemperature; }
        public BigDecimal getStunnerVoltage() { return stunnerVoltage; }
        public void setStunnerVoltage(BigDecimal stunnerVoltage) { this.stunnerVoltage = stunnerVoltage; }
        public List<String> getDefectReasonCodes() { return defectReasonCodes; }
        public void setDefectReasonCodes(List<String> defectReasonCodes) { this.defectReasonCodes = defectReasonCodes; }
        public List<String> getDefectReasonNames() { return defectReasonNames; }
        public void setDefectReasonNames(List<String> defectReasonNames) { this.defectReasonNames = defectReasonNames; }
        public String getInspectedByName() { return inspectedByName; }
        public void setInspectedByName(String inspectedByName) { this.inspectedByName = inspectedByName; }
        public LocalDateTime getInspectedAt() { return inspectedAt; }
        public void setInspectedAt(LocalDateTime inspectedAt) { this.inspectedAt = inspectedAt; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getTotalInspections() { return totalInspections; }
    public void setTotalInspections(int totalInspections) { this.totalInspections = totalInspections; }
    public int getTotalUniqueAffectedHeads() { return totalUniqueAffectedHeads; }
    public void setTotalUniqueAffectedHeads(int totalUniqueAffectedHeads) { this.totalUniqueAffectedHeads = totalUniqueAffectedHeads; }
    public int getTotalFcbHeads() { return totalFcbHeads; }
    public void setTotalFcbHeads(int totalFcbHeads) { this.totalFcbHeads = totalFcbHeads; }
    public int getTotalFccHeads() { return totalFccHeads; }
    public void setTotalFccHeads(int totalFccHeads) { this.totalFccHeads = totalFccHeads; }
    public int getTotalFullyCondemnedHeads() { return totalFullyCondemnedHeads; }
    public void setTotalFullyCondemnedHeads(int totalFullyCondemnedHeads) { this.totalFullyCondemnedHeads = totalFullyCondemnedHeads; }
    public List<QaDefectFrequencyDto> getDefectFrequencies() { return defectFrequencies; }
    public void setDefectFrequencies(List<QaDefectFrequencyDto> defectFrequencies) { this.defectFrequencies = defectFrequencies; }
    public List<QaDefectDetailRow> getInspectionRows() { return inspectionRows; }
    public void setInspectionRows(List<QaDefectDetailRow> inspectionRows) { this.inspectionRows = inspectionRows; }
}
