package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "production_qa_inspections")
public class ProductionQaInspection {

    public static final BigDecimal DEFAULT_FCB_ALLOWANCE_RATE = new BigDecimal("0.040000"); // 4%
    public static final BigDecimal DEFAULT_FCC_ALLOWANCE_RATE = new BigDecimal("0.010000"); // 1%

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "inspection_number", length = 50, nullable = false, unique = true)
    private String inspectionNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "disposition", length = 30, nullable = false)
    private QaProductDisposition disposition;

    @Column(name = "affected_heads", nullable = false)
    private Integer affectedHeads;

    @Column(name = "fcb_allowance_rate", precision = 8, scale = 6, nullable = false)
    private BigDecimal fcbAllowanceRate = DEFAULT_FCB_ALLOWANCE_RATE;

    @Column(name = "fcb_allowance_heads", nullable = false)
    private Integer fcbAllowanceHeads = 0;

    @Column(name = "fcc_allowance_rate", precision = 8, scale = 6, nullable = false)
    private BigDecimal fccAllowanceRate = DEFAULT_FCC_ALLOWANCE_RATE;

    @Column(name = "fcc_allowance_heads", nullable = false)
    private Integer fccAllowanceHeads = 0;

    @Column(name = "recovered_parts_weight_kg", precision = 12, scale = 3)
    private BigDecimal recoveredPartsWeightKg;

    @Column(name = "condemned_parts_weight_kg", precision = 12, scale = 3)
    private BigDecimal condemnedPartsWeightKg;

    @Column(name = "fully_condemned_weight_kg", precision = 12, scale = 3)
    private BigDecimal fullyCondemnedWeightKg;

    @Column(name = "conveyor_speed", precision = 10, scale = 2)
    private BigDecimal conveyorSpeed;

    @Column(name = "scalder_temperature", precision = 6, scale = 2)
    private BigDecimal scalderTemperature;

    @Column(name = "stunner_voltage", precision = 8, scale = 2)
    private BigDecimal stunnerVoltage;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "production_qa_inspection_reasons",
            joinColumns = @JoinColumn(name = "inspection_id"),
            inverseJoinColumns = @JoinColumn(name = "defect_reason_id")
    )
    private Set<QaDefectReason> defectReasons = new HashSet<>();

    @OneToMany(mappedBy = "inspection", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionFccRecoveryDetail> recoveryDetails = new ArrayList<>();

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspected_by")
    private Employees inspectedBy;

    @Column(name = "inspected_at", nullable = false)
    private LocalDateTime inspectedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ProductionQaInspection() {
    }

    /**
     * Recalculates FCB and FCC allowances based on processed heads count.
     */
    public void recalculateAllowances(int processedHeads) {
        if (fcbAllowanceRate == null) {
            fcbAllowanceRate = DEFAULT_FCB_ALLOWANCE_RATE;
        }
        if (fccAllowanceRate == null) {
            fccAllowanceRate = DEFAULT_FCC_ALLOWANCE_RATE;
        }
        if (processedHeads > 0) {
            this.fcbAllowanceHeads = (int) Math.round(processedHeads * fcbAllowanceRate.doubleValue());
            this.fccAllowanceHeads = (int) Math.round(processedHeads * fccAllowanceRate.doubleValue());
        } else {
            this.fcbAllowanceHeads = 0;
            this.fccAllowanceHeads = 0;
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
        if (inspectedAt == null) {
            inspectedAt = LocalDateTime.now();
        }
        if (fcbAllowanceRate == null) {
            fcbAllowanceRate = DEFAULT_FCB_ALLOWANCE_RATE;
        }
        if (fccAllowanceRate == null) {
            fccAllowanceRate = DEFAULT_FCC_ALLOWANCE_RATE;
        }
        if (fcbAllowanceHeads == null) {
            fcbAllowanceHeads = 0;
        }
        if (fccAllowanceHeads == null) {
            fccAllowanceHeads = 0;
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

    public String getInspectionNumber() {
        return inspectionNumber;
    }

    public void setInspectionNumber(String inspectionNumber) {
        this.inspectionNumber = inspectionNumber;
    }

    public ProductionOrder getProductionOrder() {
        return productionOrder;
    }

    public void setProductionOrder(ProductionOrder productionOrder) {
        this.productionOrder = productionOrder;
    }

    public QaProductDisposition getDisposition() {
        return disposition;
    }

    public void setDisposition(QaProductDisposition disposition) {
        this.disposition = disposition;
    }

    public Integer getAffectedHeads() {
        return affectedHeads;
    }

    public void setAffectedHeads(Integer affectedHeads) {
        this.affectedHeads = affectedHeads;
    }

    public BigDecimal getFcbAllowanceRate() {
        return fcbAllowanceRate;
    }

    public void setFcbAllowanceRate(BigDecimal fcbAllowanceRate) {
        this.fcbAllowanceRate = fcbAllowanceRate;
    }

    public Integer getFcbAllowanceHeads() {
        return fcbAllowanceHeads;
    }

    public void setFcbAllowanceHeads(Integer fcbAllowanceHeads) {
        this.fcbAllowanceHeads = fcbAllowanceHeads;
    }

    public BigDecimal getFccAllowanceRate() {
        return fccAllowanceRate;
    }

    public void setFccAllowanceRate(BigDecimal fccAllowanceRate) {
        this.fccAllowanceRate = fccAllowanceRate;
    }

    public Integer getFccAllowanceHeads() {
        return fccAllowanceHeads;
    }

    public void setFccAllowanceHeads(Integer fccAllowanceHeads) {
        this.fccAllowanceHeads = fccAllowanceHeads;
    }

    public BigDecimal getRecoveredPartsWeightKg() {
        return recoveredPartsWeightKg;
    }

    public void setRecoveredPartsWeightKg(BigDecimal recoveredPartsWeightKg) {
        this.recoveredPartsWeightKg = recoveredPartsWeightKg;
    }

    public BigDecimal getCondemnedPartsWeightKg() {
        return condemnedPartsWeightKg;
    }

    public void setCondemnedPartsWeightKg(BigDecimal condemnedPartsWeightKg) {
        this.condemnedPartsWeightKg = condemnedPartsWeightKg;
    }

    public BigDecimal getFullyCondemnedWeightKg() {
        return fullyCondemnedWeightKg;
    }

    public void setFullyCondemnedWeightKg(BigDecimal fullyCondemnedWeightKg) {
        this.fullyCondemnedWeightKg = fullyCondemnedWeightKg;
    }

    public BigDecimal getConveyorSpeed() {
        return conveyorSpeed;
    }

    public void setConveyorSpeed(BigDecimal conveyorSpeed) {
        this.conveyorSpeed = conveyorSpeed;
    }

    public BigDecimal getScalderTemperature() {
        return scalderTemperature;
    }

    public void setScalderTemperature(BigDecimal scalderTemperature) {
        this.scalderTemperature = scalderTemperature;
    }

    public BigDecimal getStunnerVoltage() {
        return stunnerVoltage;
    }

    public void setStunnerVoltage(BigDecimal stunnerVoltage) {
        this.stunnerVoltage = stunnerVoltage;
    }

    public Set<QaDefectReason> getDefectReasons() {
        return defectReasons;
    }

    public void setDefectReasons(Set<QaDefectReason> defectReasons) {
        this.defectReasons = defectReasons;
    }

    public List<ProductionFccRecoveryDetail> getRecoveryDetails() {
        return recoveryDetails;
    }

    public void setRecoveryDetails(List<ProductionFccRecoveryDetail> recoveryDetails) {
        this.recoveryDetails = recoveryDetails;
    }

    public void addRecoveryDetail(ProductionFccRecoveryDetail detail) {
        recoveryDetails.add(detail);
        detail.setInspection(this);
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Employees getInspectedBy() {
        return inspectedBy;
    }

    public void setInspectedBy(Employees inspectedBy) {
        this.inspectedBy = inspectedBy;
    }

    public LocalDateTime getInspectedAt() {
        return inspectedAt;
    }

    public void setInspectedAt(LocalDateTime inspectedAt) {
        this.inspectedAt = inspectedAt;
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
