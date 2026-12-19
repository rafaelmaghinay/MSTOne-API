package com.mstiniofoodplant.mstone.dto.production.byproduct;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ByProductOcrExtractResponse {

    private String providerUsed;
    private boolean tallySheetParsed;
    private boolean recoveryReportParsed;
    private LocalDate reportDate;
    private BigDecimal paperTotalNetWeightKg;
    private BigDecimal effectiveTotalNetWeightKg;
    private String preparedByName;
    private String verifiedByName;
    private List<ByProductItemDto> items = List.of();
    private BigDecimal totalByProductKilos = BigDecimal.ZERO;
    private BigDecimal totalRecoveryPercent = BigDecimal.ZERO;
    private List<ByProductOcrDiscrepancyDto> discrepancies = List.of();
    private List<String> notes = List.of();

    public String getProviderUsed() { return providerUsed; }
    public void setProviderUsed(String providerUsed) { this.providerUsed = providerUsed; }

    public boolean isTallySheetParsed() { return tallySheetParsed; }
    public void setTallySheetParsed(boolean tallySheetParsed) { this.tallySheetParsed = tallySheetParsed; }

    public boolean isRecoveryReportParsed() { return recoveryReportParsed; }
    public void setRecoveryReportParsed(boolean recoveryReportParsed) { this.recoveryReportParsed = recoveryReportParsed; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public BigDecimal getPaperTotalNetWeightKg() { return paperTotalNetWeightKg; }
    public void setPaperTotalNetWeightKg(BigDecimal paperTotalNetWeightKg) { this.paperTotalNetWeightKg = paperTotalNetWeightKg; }

    public BigDecimal getEffectiveTotalNetWeightKg() { return effectiveTotalNetWeightKg; }
    public void setEffectiveTotalNetWeightKg(BigDecimal effectiveTotalNetWeightKg) { this.effectiveTotalNetWeightKg = effectiveTotalNetWeightKg; }

    public String getPreparedByName() { return preparedByName; }
    public void setPreparedByName(String preparedByName) { this.preparedByName = preparedByName; }

    public String getVerifiedByName() { return verifiedByName; }
    public void setVerifiedByName(String verifiedByName) { this.verifiedByName = verifiedByName; }

    public List<ByProductItemDto> getItems() { return items; }
    public void setItems(List<ByProductItemDto> items) { this.items = items; }

    public BigDecimal getTotalByProductKilos() { return totalByProductKilos; }
    public void setTotalByProductKilos(BigDecimal totalByProductKilos) { this.totalByProductKilos = totalByProductKilos; }

    public BigDecimal getTotalRecoveryPercent() { return totalRecoveryPercent; }
    public void setTotalRecoveryPercent(BigDecimal totalRecoveryPercent) { this.totalRecoveryPercent = totalRecoveryPercent; }

    public List<ByProductOcrDiscrepancyDto> getDiscrepancies() { return discrepancies; }
    public void setDiscrepancies(List<ByProductOcrDiscrepancyDto> discrepancies) { this.discrepancies = discrepancies; }

    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) { this.notes = notes; }
}
