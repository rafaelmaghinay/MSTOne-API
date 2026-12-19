package com.mstiniofoodplant.mstone.dto.production.ocr;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ReceivingOcrExtractResponse {

    private String providerUsed;
    private boolean withdrawalFormParsed;
    private boolean tallySheetParsed;

    // Header & Flock Info
    private LocalDate documentDate;
    private String supplierName;
    private String farmOrigin;
    private String broilerAddress;
    private String plateNumber;
    private String tripNumber;
    private String truckSealNumber;
    private String driverName;
    private String penNumber;
    private String sex;
    private Integer broilerAge;
    private Integer headsWithdrawnFromBroiler;
    private Integer authorizedTotalCoops;
    private Integer birdsPerCoop;
    private Integer numberOfHarvesters;
    private String remarks;

    // Actual Timestamps (anchored to document/production date)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime feedsWithdrawalTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime baviDepartureTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime farmArrivalTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime loadingStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime loadingEndTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime farmDepartureTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime baviArrivalTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime weighingTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime weighingFinishedTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime hangingTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime hangingFinishedTime;

    // Tally Sheet Rows & Tare Weights
    private List<TallyRowDto> tallyRows = List.of();
    private List<TareRowDto> tareRows = List.of();

    // Deductions (DOA / DAA / Small Birds)
    private ReceivingDeductionsDto deductions;

    // Auto-Calculated Summary vs Paper Handwritten Summary
    private ReceivingCalculatedSummaryDto calculatedSummary;
    private ReceivingPaperSummaryDto paperSummary;
    private List<ReceivingOcrDiscrepancyDto> discrepancies = List.of();
    private List<String> notes = List.of();

    public ReceivingOcrExtractResponse() {
    }

    public String getProviderUsed() { return providerUsed; }
    public void setProviderUsed(String providerUsed) { this.providerUsed = providerUsed; }
    public boolean isWithdrawalFormParsed() { return withdrawalFormParsed; }
    public void setWithdrawalFormParsed(boolean withdrawalFormParsed) { this.withdrawalFormParsed = withdrawalFormParsed; }
    public boolean isTallySheetParsed() { return tallySheetParsed; }
    public void setTallySheetParsed(boolean tallySheetParsed) { this.tallySheetParsed = tallySheetParsed; }
    public LocalDate getDocumentDate() { return documentDate; }
    public void setDocumentDate(LocalDate documentDate) { this.documentDate = documentDate; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getFarmOrigin() { return farmOrigin; }
    public void setFarmOrigin(String farmOrigin) { this.farmOrigin = farmOrigin; }
    public String getBroilerAddress() { return broilerAddress; }
    public void setBroilerAddress(String broilerAddress) { this.broilerAddress = broilerAddress; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getTripNumber() { return tripNumber; }
    public void setTripNumber(String tripNumber) { this.tripNumber = tripNumber; }
    public String getTruckSealNumber() { return truckSealNumber; }
    public void setTruckSealNumber(String truckSealNumber) { this.truckSealNumber = truckSealNumber; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getPenNumber() { return penNumber; }
    public void setPenNumber(String penNumber) { this.penNumber = penNumber; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public Integer getBroilerAge() { return broilerAge; }
    public void setBroilerAge(Integer broilerAge) { this.broilerAge = broilerAge; }
    public Integer getHeadsWithdrawnFromBroiler() { return headsWithdrawnFromBroiler; }
    public void setHeadsWithdrawnFromBroiler(Integer headsWithdrawnFromBroiler) { this.headsWithdrawnFromBroiler = headsWithdrawnFromBroiler; }
    public Integer getAuthorizedTotalCoops() { return authorizedTotalCoops; }
    public void setAuthorizedTotalCoops(Integer authorizedTotalCoops) { this.authorizedTotalCoops = authorizedTotalCoops; }
    public Integer getBirdsPerCoop() { return birdsPerCoop; }
    public void setBirdsPerCoop(Integer birdsPerCoop) { this.birdsPerCoop = birdsPerCoop; }
    public Integer getNumberOfHarvesters() { return numberOfHarvesters; }
    public void setNumberOfHarvesters(Integer numberOfHarvesters) { this.numberOfHarvesters = numberOfHarvesters; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public LocalDateTime getFeedsWithdrawalTime() { return feedsWithdrawalTime; }
    public void setFeedsWithdrawalTime(LocalDateTime feedsWithdrawalTime) { this.feedsWithdrawalTime = feedsWithdrawalTime; }
    public LocalDateTime getBaviDepartureTime() { return baviDepartureTime; }
    public void setBaviDepartureTime(LocalDateTime baviDepartureTime) { this.baviDepartureTime = baviDepartureTime; }
    public LocalDateTime getFarmArrivalTime() { return farmArrivalTime; }
    public void setFarmArrivalTime(LocalDateTime farmArrivalTime) { this.farmArrivalTime = farmArrivalTime; }
    public LocalDateTime getLoadingStartTime() { return loadingStartTime; }
    public void setLoadingStartTime(LocalDateTime loadingStartTime) { this.loadingStartTime = loadingStartTime; }
    public LocalDateTime getLoadingEndTime() { return loadingEndTime; }
    public void setLoadingEndTime(LocalDateTime loadingEndTime) { this.loadingEndTime = loadingEndTime; }
    public LocalDateTime getFarmDepartureTime() { return farmDepartureTime; }
    public void setFarmDepartureTime(LocalDateTime farmDepartureTime) { this.farmDepartureTime = farmDepartureTime; }
    public LocalDateTime getBaviArrivalTime() { return baviArrivalTime; }
    public void setBaviArrivalTime(LocalDateTime baviArrivalTime) { this.baviArrivalTime = baviArrivalTime; }
    public LocalDateTime getWeighingTime() { return weighingTime; }
    public void setWeighingTime(LocalDateTime weighingTime) { this.weighingTime = weighingTime; }
    public LocalDateTime getWeighingFinishedTime() { return weighingFinishedTime; }
    public void setWeighingFinishedTime(LocalDateTime weighingFinishedTime) { this.weighingFinishedTime = weighingFinishedTime; }
    public LocalDateTime getHangingTime() { return hangingTime; }
    public void setHangingTime(LocalDateTime hangingTime) { this.hangingTime = hangingTime; }
    public LocalDateTime getHangingFinishedTime() { return hangingFinishedTime; }
    public void setHangingFinishedTime(LocalDateTime hangingFinishedTime) { this.hangingFinishedTime = hangingFinishedTime; }
    public List<TallyRowDto> getTallyRows() { return tallyRows; }
    public void setTallyRows(List<TallyRowDto> tallyRows) { this.tallyRows = tallyRows != null ? tallyRows : List.of(); }
    public List<TareRowDto> getTareRows() { return tareRows; }
    public void setTareRows(List<TareRowDto> tareRows) { this.tareRows = tareRows != null ? tareRows : List.of(); }
    public ReceivingDeductionsDto getDeductions() { return deductions; }
    public void setDeductions(ReceivingDeductionsDto deductions) { this.deductions = deductions; }
    public ReceivingCalculatedSummaryDto getCalculatedSummary() { return calculatedSummary; }
    public void setCalculatedSummary(ReceivingCalculatedSummaryDto calculatedSummary) { this.calculatedSummary = calculatedSummary; }
    public ReceivingPaperSummaryDto getPaperSummary() { return paperSummary; }
    public void setPaperSummary(ReceivingPaperSummaryDto paperSummary) { this.paperSummary = paperSummary; }
    public List<ReceivingOcrDiscrepancyDto> getDiscrepancies() { return discrepancies; }
    public void setDiscrepancies(List<ReceivingOcrDiscrepancyDto> discrepancies) { this.discrepancies = discrepancies != null ? discrepancies : List.of(); }
    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) { this.notes = notes != null ? notes : List.of(); }
}
