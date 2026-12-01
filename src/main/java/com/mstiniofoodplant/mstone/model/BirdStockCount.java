package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.BirdStockCountStatus;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "bird_stock_counts")
public class BirdStockCount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "count_number", length = 50, nullable = false, unique = true)
    private String countNumber;

    @Column(name = "count_date", nullable = false)
    private LocalDate countDate;

    @Column(name = "stock_category", length = 30, nullable = false)
    private String stockCategory = "ALL"; // ALL, LIVE_CHICKEN, DRESSED_CHICKEN

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private BirdStockLocation location;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private BirdStockCountStatus status = BirdStockCountStatus.IN_PROGRESS;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counted_by")
    private Employees countedBy;

    @Column(name = "finalized_at")
    private LocalDateTime finalizedAt;

    @Column(name = "has_discrepancy", nullable = false)
    private Boolean hasDiscrepancy = false;

    @Column(name = "total_variance_heads", nullable = false)
    private Integer totalVarianceHeads = 0;

    @Column(name = "total_variance_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal totalVarianceWeightKg = BigDecimal.ZERO;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @OneToMany(mappedBy = "count", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BirdStockCountDetail> details = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BirdStockCount() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (countDate == null) countDate = LocalDate.now();
        if (stockCategory == null || stockCategory.isBlank()) stockCategory = "ALL";
        if (status == null) status = BirdStockCountStatus.IN_PROGRESS;
        if (hasDiscrepancy == null) hasDiscrepancy = false;
        if (totalVarianceHeads == null) totalVarianceHeads = 0;
        if (totalVarianceWeightKg == null) totalVarianceWeightKg = BigDecimal.ZERO;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addDetail(BirdStockCountDetail detail) {
        detail.setCount(this);
        this.details.add(detail);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getCountNumber() { return countNumber; }
    public void setCountNumber(String countNumber) { this.countNumber = countNumber; }

    public LocalDate getCountDate() { return countDate; }
    public void setCountDate(LocalDate countDate) { this.countDate = countDate; }

    public String getStockCategory() { return stockCategory; }
    public void setStockCategory(String stockCategory) { this.stockCategory = stockCategory; }

    public BirdStockLocation getLocation() { return location; }
    public void setLocation(BirdStockLocation location) { this.location = location; }

    public BirdStockCountStatus getStatus() { return status; }
    public void setStatus(BirdStockCountStatus status) { this.status = status; }

    public Employees getCountedBy() { return countedBy; }
    public void setCountedBy(Employees countedBy) { this.countedBy = countedBy; }

    public LocalDateTime getFinalizedAt() { return finalizedAt; }
    public void setFinalizedAt(LocalDateTime finalizedAt) { this.finalizedAt = finalizedAt; }

    public Boolean getHasDiscrepancy() { return hasDiscrepancy; }
    public void setHasDiscrepancy(Boolean hasDiscrepancy) { this.hasDiscrepancy = hasDiscrepancy; }

    public Integer getTotalVarianceHeads() { return totalVarianceHeads; }
    public void setTotalVarianceHeads(Integer totalVarianceHeads) { this.totalVarianceHeads = totalVarianceHeads; }

    public BigDecimal getTotalVarianceWeightKg() { return totalVarianceWeightKg; }
    public void setTotalVarianceWeightKg(BigDecimal totalVarianceWeightKg) { this.totalVarianceWeightKg = totalVarianceWeightKg; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public List<BirdStockCountDetail> getDetails() { return details; }
    public void setDetails(List<BirdStockCountDetail> details) { this.details = details; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
