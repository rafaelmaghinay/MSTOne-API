package com.mstiniofoodplant.mstone.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import java.util.UUID;

@Entity
@Table(name = "live_chicken_receipts")
public class LiveChickenReceipt {

    public static final BigDecimal DEFAULT_ALLOWANCE_RATE = new BigDecimal("0.003300");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "receiving_number", length = 50, nullable = false, unique = true)
    private String receivingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    @Column(name = "supplier_name", length = 150, nullable = false)
    private String supplierName;

    @Column(name = "farm_origin", length = 150)
    private String farmOrigin;

    @Column(name = "plate_number", length = 50, nullable = false)
    private String plateNumber;

    @Column(name = "driver_name", length = 100)
    private String driverName;

    @Column(name = "truck_seal_number", length = 100)
    private String truckSealNumber;

    @Column(name = "trucking_company", length = 150)
    private String truckingCompany;

    @Column(name = "helper_1", length = 100)
    private String helper1;

    @Column(name = "helper_2", length = 100)
    private String helper2;

    @Column(name = "total_coops")
    private Integer totalCoops;

    @Column(name = "broiler_age")
    private Integer broilerAge;

    @Column(name = "building", length = 100)
    private String building;

    @Column(name = "pen_number", length = 50)
    private String penNumber;

    @Column(name = "sex", length = 10)
    private String sex;

    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;

    @Column(name = "unloading_start")
    private LocalDateTime unloadingStart;

    @Column(name = "unloading_end")
    private LocalDateTime unloadingEnd;

    @Column(name = "delivered_heads", nullable = false)
    private Integer deliveredHeads;

    @Column(name = "actual_doa", nullable = false)
    private Integer actualDoa = 0;

    @Column(name = "accepted_heads", nullable = false)
    private Integer acceptedHeads;

    @Column(name = "actual_daa", nullable = false)
    private Integer actualDaa = 0;

    @Column(name = "available_heads", nullable = false)
    private Integer availableHeads;

    @Column(name = "net_live_weight_kg", precision = 12, scale = 2, nullable = false)
    private BigDecimal netLiveWeightKg;

    @Column(name = "average_live_weight_kg", precision = 6, scale = 3)
    private BigDecimal averageLiveWeightKg;

    @Column(name = "doa_allowance_rate", precision = 8, scale = 6, nullable = false)
    private BigDecimal doaAllowanceRate = DEFAULT_ALLOWANCE_RATE;

    @Column(name = "doa_allowance_heads", nullable = false)
    private Integer doaAllowanceHeads = 0;

    @Column(name = "daa_allowance_rate", precision = 8, scale = 6, nullable = false)
    private BigDecimal daaAllowanceRate = DEFAULT_ALLOWANCE_RATE;

    @Column(name = "daa_allowance_heads", nullable = false)
    private Integer daaAllowanceHeads = 0;

    @Column(name = "doa_exceeded", nullable = false)
    private Boolean doaExceeded = false;

    @Column(name = "daa_exceeded", nullable = false)
    private Boolean daaExceeded = false;

    @Column(name = "bird_stock_release_id")
    private UUID birdStockReleaseId;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_by")
    private Employees receivedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public LiveChickenReceipt() {
    }

    /**
     * Recalculates all dependent allowances, counts, and averages according to official plant formulas:
     * - DOA allowance = Math.round(deliveredHeads * doaAllowanceRate)
     * - acceptedHeads = deliveredHeads - actualDoa
     * - DAA allowance = Math.round(acceptedHeads * daaAllowanceRate)
     * - availableHeads = acceptedHeads - actualDaa
     * - averageLiveWeightKg = netLiveWeightKg / deliveredHeads
     */
    public void recalculateAllowances() {
        if (doaAllowanceRate == null) {
            doaAllowanceRate = DEFAULT_ALLOWANCE_RATE;
        }
        if (daaAllowanceRate == null) {
            daaAllowanceRate = DEFAULT_ALLOWANCE_RATE;
        }
        if (actualDoa == null) {
            actualDoa = 0;
        }
        if (actualDaa == null) {
            actualDaa = 0;
        }

        if (deliveredHeads != null && deliveredHeads > 0) {
            this.doaAllowanceHeads = (int) Math.round(deliveredHeads * doaAllowanceRate.doubleValue());
            this.acceptedHeads = deliveredHeads - actualDoa;
            this.daaAllowanceHeads = (int) Math.round(acceptedHeads * daaAllowanceRate.doubleValue());
            this.availableHeads = acceptedHeads - actualDaa;

            this.doaExceeded = actualDoa > doaAllowanceHeads;
            this.daaExceeded = actualDaa > daaAllowanceHeads;

            if (netLiveWeightKg != null && netLiveWeightKg.compareTo(BigDecimal.ZERO) > 0) {
                this.averageLiveWeightKg = netLiveWeightKg.divide(BigDecimal.valueOf(deliveredHeads), 3, RoundingMode.HALF_UP);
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
        if (arrivalTime == null) {
            arrivalTime = LocalDateTime.now();
        }
        if (sex != null && !sex.trim().isEmpty()) {
            this.sex = sex.trim().toUpperCase();
        }
        recalculateAllowances();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (sex != null && !sex.trim().isEmpty()) {
            this.sex = sex.trim().toUpperCase();
        }
        recalculateAllowances();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReceivingNumber() {
        return receivingNumber;
    }

    public void setReceivingNumber(String receivingNumber) {
        this.receivingNumber = receivingNumber;
    }

    public ProductionOrder getProductionOrder() {
        return productionOrder;
    }

    public void setProductionOrder(ProductionOrder productionOrder) {
        this.productionOrder = productionOrder;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getFarmOrigin() {
        return farmOrigin;
    }

    public void setFarmOrigin(String farmOrigin) {
        this.farmOrigin = farmOrigin;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public LocalDateTime getUnloadingStart() {
        return unloadingStart;
    }

    public void setUnloadingStart(LocalDateTime unloadingStart) {
        this.unloadingStart = unloadingStart;
    }

    public LocalDateTime getUnloadingEnd() {
        return unloadingEnd;
    }

    public void setUnloadingEnd(LocalDateTime unloadingEnd) {
        this.unloadingEnd = unloadingEnd;
    }

    public Integer getDeliveredHeads() {
        return deliveredHeads;
    }

    public void setDeliveredHeads(Integer deliveredHeads) {
        this.deliveredHeads = deliveredHeads;
    }

    public Integer getActualDoa() {
        return actualDoa;
    }

    public void setActualDoa(Integer actualDoa) {
        this.actualDoa = actualDoa;
    }

    public Integer getAcceptedHeads() {
        return acceptedHeads;
    }

    public void setAcceptedHeads(Integer acceptedHeads) {
        this.acceptedHeads = acceptedHeads;
    }

    public Integer getActualDaa() {
        return actualDaa;
    }

    public void setActualDaa(Integer actualDaa) {
        this.actualDaa = actualDaa;
    }

    public Integer getAvailableHeads() {
        return availableHeads;
    }

    public void setAvailableHeads(Integer availableHeads) {
        this.availableHeads = availableHeads;
    }

    public BigDecimal getNetLiveWeightKg() {
        return netLiveWeightKg;
    }

    public void setNetLiveWeightKg(BigDecimal netLiveWeightKg) {
        this.netLiveWeightKg = netLiveWeightKg;
    }

    public BigDecimal getAverageLiveWeightKg() {
        return averageLiveWeightKg;
    }

    public void setAverageLiveWeightKg(BigDecimal averageLiveWeightKg) {
        this.averageLiveWeightKg = averageLiveWeightKg;
    }

    public BigDecimal getDoaAllowanceRate() {
        return doaAllowanceRate;
    }

    public void setDoaAllowanceRate(BigDecimal doaAllowanceRate) {
        this.doaAllowanceRate = doaAllowanceRate;
    }

    public Integer getDoaAllowanceHeads() {
        return doaAllowanceHeads;
    }

    public void setDoaAllowanceHeads(Integer doaAllowanceHeads) {
        this.doaAllowanceHeads = doaAllowanceHeads;
    }

    public BigDecimal getDaaAllowanceRate() {
        return daaAllowanceRate;
    }

    public void setDaaAllowanceRate(BigDecimal daaAllowanceRate) {
        this.daaAllowanceRate = daaAllowanceRate;
    }

    public Integer getDaaAllowanceHeads() {
        return daaAllowanceHeads;
    }

    public void setDaaAllowanceHeads(Integer daaAllowanceHeads) {
        this.daaAllowanceHeads = daaAllowanceHeads;
    }

    public Boolean getDoaExceeded() {
        return doaExceeded;
    }

    public void setDoaExceeded(Boolean doaExceeded) {
        this.doaExceeded = doaExceeded;
    }

    public Boolean getDaaExceeded() {
        return daaExceeded;
    }

    public void setDaaExceeded(Boolean daaExceeded) {
        this.daaExceeded = daaExceeded;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Employees getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(Employees receivedBy) {
        this.receivedBy = receivedBy;
    }

    public String getTruckSealNumber() {
        return truckSealNumber;
    }

    public void setTruckSealNumber(String truckSealNumber) {
        this.truckSealNumber = truckSealNumber;
    }

    public String getTruckingCompany() {
        return truckingCompany;
    }

    public void setTruckingCompany(String truckingCompany) {
        this.truckingCompany = truckingCompany;
    }

    public String getHelper1() {
        return helper1;
    }

    public void setHelper1(String helper1) {
        this.helper1 = helper1;
    }

    public String getHelper2() {
        return helper2;
    }

    public void setHelper2(String helper2) {
        this.helper2 = helper2;
    }

    public Integer getTotalCoops() {
        return totalCoops;
    }

    public void setTotalCoops(Integer totalCoops) {
        this.totalCoops = totalCoops;
    }

    public Integer getBroilerAge() {
        return broilerAge;
    }

    public void setBroilerAge(Integer broilerAge) {
        this.broilerAge = broilerAge;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public String getPenNumber() {
        return penNumber;
    }

    public void setPenNumber(String penNumber) {
        this.penNumber = penNumber;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public UUID getBirdStockReleaseId() {
        return birdStockReleaseId;
    }

    public void setBirdStockReleaseId(UUID birdStockReleaseId) {
        this.birdStockReleaseId = birdStockReleaseId;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
