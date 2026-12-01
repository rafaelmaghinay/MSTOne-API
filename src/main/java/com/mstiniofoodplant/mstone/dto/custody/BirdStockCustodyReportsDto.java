package com.mstiniofoodplant.mstone.dto.custody;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class BirdStockCustodyReportsDto {

    public static class DailyCustodySummaryReportResponse {
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer totalInHeads;
        private BigDecimal totalInWeightKg;
        private Integer totalOutHeads;
        private BigDecimal totalOutWeightKg;
        private Integer netChangeHeads;
        private BigDecimal netChangeWeightKg;
        private List<DailyRow> rows;

        public static class DailyRow {
            private LocalDate date;
            private String stockCategory;
            private String productCode;
            private String productName;
            private Integer receiptsHeads;
            private BigDecimal receiptsWeightKg;
            private Integer releasesHeads;
            private BigDecimal releasesWeightKg;
            private Integer adjustmentsNetHeads;
            private BigDecimal adjustmentsNetWeightKg;
            private Integer netChangeHeads;
            private BigDecimal netChangeWeightKg;

            public LocalDate getDate() { return date; }
            public void setDate(LocalDate date) { this.date = date; }
            public String getStockCategory() { return stockCategory; }
            public void setStockCategory(String stockCategory) { this.stockCategory = stockCategory; }
            public String getProductCode() { return productCode; }
            public void setProductCode(String productCode) { this.productCode = productCode; }
            public String getProductName() { return productName; }
            public void setProductName(String productName) { this.productName = productName; }
            public Integer getReceiptsHeads() { return receiptsHeads; }
            public void setReceiptsHeads(Integer receiptsHeads) { this.receiptsHeads = receiptsHeads; }
            public BigDecimal getReceiptsWeightKg() { return receiptsWeightKg; }
            public void setReceiptsWeightKg(BigDecimal receiptsWeightKg) { this.receiptsWeightKg = receiptsWeightKg; }
            public Integer getReleasesHeads() { return releasesHeads; }
            public void setReleasesHeads(Integer releasesHeads) { this.releasesHeads = releasesHeads; }
            public BigDecimal getReleasesWeightKg() { return releasesWeightKg; }
            public void setReleasesWeightKg(BigDecimal releasesWeightKg) { this.releasesWeightKg = releasesWeightKg; }
            public Integer getAdjustmentsNetHeads() { return adjustmentsNetHeads; }
            public void setAdjustmentsNetHeads(Integer adjustmentsNetHeads) { this.adjustmentsNetHeads = adjustmentsNetHeads; }
            public BigDecimal getAdjustmentsNetWeightKg() { return adjustmentsNetWeightKg; }
            public void setAdjustmentsNetWeightKg(BigDecimal adjustmentsNetWeightKg) { this.adjustmentsNetWeightKg = adjustmentsNetWeightKg; }
            public Integer getNetChangeHeads() { return netChangeHeads; }
            public void setNetChangeHeads(Integer netChangeHeads) { this.netChangeHeads = netChangeHeads; }
            public BigDecimal getNetChangeWeightKg() { return netChangeWeightKg; }
            public void setNetChangeWeightKg(BigDecimal netChangeWeightKg) { this.netChangeWeightKg = netChangeWeightKg; }
        }

        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public Integer getTotalInHeads() { return totalInHeads; }
        public void setTotalInHeads(Integer totalInHeads) { this.totalInHeads = totalInHeads; }
        public BigDecimal getTotalInWeightKg() { return totalInWeightKg; }
        public void setTotalInWeightKg(BigDecimal totalInWeightKg) { this.totalInWeightKg = totalInWeightKg; }
        public Integer getTotalOutHeads() { return totalOutHeads; }
        public void setTotalOutHeads(Integer totalOutHeads) { this.totalOutHeads = totalOutHeads; }
        public BigDecimal getTotalOutWeightKg() { return totalOutWeightKg; }
        public void setTotalOutWeightKg(BigDecimal totalOutWeightKg) { this.totalOutWeightKg = totalOutWeightKg; }
        public Integer getNetChangeHeads() { return netChangeHeads; }
        public void setNetChangeHeads(Integer netChangeHeads) { this.netChangeHeads = netChangeHeads; }
        public BigDecimal getNetChangeWeightKg() { return netChangeWeightKg; }
        public void setNetChangeWeightKg(BigDecimal netChangeWeightKg) { this.netChangeWeightKg = netChangeWeightKg; }
        public List<DailyRow> getRows() { return rows; }
        public void setRows(List<DailyRow> rows) { this.rows = rows; }
    }

    public static class CustodyReconciliationReportResponse {
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer handoverDiscrepancyCount;
        private Integer countDiscrepancyCount;
        private Integer pendingAdjustmentsCount;
        private Integer approvedAdjustmentsCount;
        private List<BirdStockReceiptResponse> handoverDiscrepancies;
        private List<BirdStockCountResponse> countDiscrepancies;
        private List<BirdStockAdjustmentResponse> adjustments;

        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public Integer getHandoverDiscrepancyCount() { return handoverDiscrepancyCount; }
        public void setHandoverDiscrepancyCount(Integer handoverDiscrepancyCount) { this.handoverDiscrepancyCount = handoverDiscrepancyCount; }
        public Integer getCountDiscrepancyCount() { return countDiscrepancyCount; }
        public void setCountDiscrepancyCount(Integer countDiscrepancyCount) { this.countDiscrepancyCount = countDiscrepancyCount; }
        public Integer getPendingAdjustmentsCount() { return pendingAdjustmentsCount; }
        public void setPendingAdjustmentsCount(Integer pendingAdjustmentsCount) { this.pendingAdjustmentsCount = pendingAdjustmentsCount; }
        public Integer getApprovedAdjustmentsCount() { return approvedAdjustmentsCount; }
        public void setApprovedAdjustmentsCount(Integer approvedAdjustmentsCount) { this.approvedAdjustmentsCount = approvedAdjustmentsCount; }
        public List<BirdStockReceiptResponse> getHandoverDiscrepancies() { return handoverDiscrepancies; }
        public void setHandoverDiscrepancies(List<BirdStockReceiptResponse> handoverDiscrepancies) { this.handoverDiscrepancies = handoverDiscrepancies; }
        public List<BirdStockCountResponse> getCountDiscrepancies() { return countDiscrepancies; }
        public void setCountDiscrepancies(List<BirdStockCountResponse> countDiscrepancies) { this.countDiscrepancies = countDiscrepancies; }
        public List<BirdStockAdjustmentResponse> getAdjustments() { return adjustments; }
        public void setAdjustments(List<BirdStockAdjustmentResponse> adjustments) { this.adjustments = adjustments; }
    }
}
