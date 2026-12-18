package com.mstiniofoodplant.mstone.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mstiniofoodplant.mstone.enums.AssetCondition;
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
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "project_material_request_items")
public class ProjectMaterialRequestItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    @JsonIgnore
    private ProjectMaterialRequest request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private ItemAsset asset;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private StorageLocation location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_location_id")
    private StorageLocation returnLocation;

    @Column(name = "requested_quantity", precision = 12, scale = 2, nullable = false)
    private BigDecimal requestedQuantity = BigDecimal.ONE;

    @Column(name = "released_quantity", precision = 12, scale = 2, nullable = false)
    private BigDecimal releasedQuantity = BigDecimal.ZERO;

    @Column(name = "returned_quantity", precision = 12, scale = 2, nullable = false)
    private BigDecimal returnedQuantity = BigDecimal.ZERO;

    @Column(name = "unit_cost_snapshot", precision = 12, scale = 2, nullable = false)
    private BigDecimal unitCostSnapshot = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "return_condition", length = 30)
    private AssetCondition returnCondition;

    @Column(name = "asset_returned_at")
    private LocalDateTime assetReturnedAt;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (requestedQuantity == null) requestedQuantity = BigDecimal.ONE;
        if (releasedQuantity == null) releasedQuantity = BigDecimal.ZERO;
        if (returnedQuantity == null) returnedQuantity = BigDecimal.ZERO;
        if (unitCostSnapshot == null) unitCostSnapshot = BigDecimal.ZERO;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public ProjectMaterialRequestItem() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ProjectMaterialRequest getRequest() {
        return request;
    }

    public void setRequest(ProjectMaterialRequest request) {
        this.request = request;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public ItemAsset getAsset() {
        return asset;
    }

    public void setAsset(ItemAsset asset) {
        this.asset = asset;
    }

    public StorageLocation getLocation() {
        return location;
    }

    public void setLocation(StorageLocation location) {
        this.location = location;
    }

    public StorageLocation getReturnLocation() {
        return returnLocation;
    }

    public void setReturnLocation(StorageLocation returnLocation) {
        this.returnLocation = returnLocation;
    }

    public BigDecimal getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(BigDecimal requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }

    public BigDecimal getReleasedQuantity() {
        return releasedQuantity;
    }

    public void setReleasedQuantity(BigDecimal releasedQuantity) {
        this.releasedQuantity = releasedQuantity;
    }

    public BigDecimal getReturnedQuantity() {
        return returnedQuantity;
    }

    public void setReturnedQuantity(BigDecimal returnedQuantity) {
        this.returnedQuantity = returnedQuantity;
    }

    public BigDecimal getUnitCostSnapshot() {
        return unitCostSnapshot;
    }

    public void setUnitCostSnapshot(BigDecimal unitCostSnapshot) {
        this.unitCostSnapshot = unitCostSnapshot;
    }

    public AssetCondition getReturnCondition() {
        return returnCondition;
    }

    public void setReturnCondition(AssetCondition returnCondition) {
        this.returnCondition = returnCondition;
    }

    public LocalDateTime getAssetReturnedAt() {
        return assetReturnedAt;
    }

    public void setAssetReturnedAt(LocalDateTime assetReturnedAt) {
        this.assetReturnedAt = assetReturnedAt;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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
