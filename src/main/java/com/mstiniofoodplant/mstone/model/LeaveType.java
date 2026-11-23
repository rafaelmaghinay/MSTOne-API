package com.mstiniofoodplant.mstone.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "leave_types")
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 30, unique = true)
    private String code;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "default_entitlement", precision = 5, scale = 2)
    private BigDecimal defaultEntitlement;

    @Column(name = "requires_advance_notice", nullable = false)
    private Boolean requiresAdvanceNotice = false;

    @Column(name = "advance_notice_days", nullable = false)
    private Integer advanceNoticeDays = 0;

    @Column(name = "requires_document", nullable = false)
    private Boolean requiresDocument = false;

    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid = true;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (requiresAdvanceNotice == null) {
            requiresAdvanceNotice = false;
        }
        if (advanceNoticeDays == null) {
            advanceNoticeDays = 0;
        }
        if (requiresDocument == null) {
            requiresDocument = false;
        }
        if (isPaid == null) {
            isPaid = true;
        }
        if (isActive == null) {
            isActive = true;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getDefaultEntitlement() {
        return defaultEntitlement;
    }

    public void setDefaultEntitlement(BigDecimal defaultEntitlement) {
        this.defaultEntitlement = defaultEntitlement;
    }

    public Boolean getRequiresAdvanceNotice() {
        return requiresAdvanceNotice;
    }

    public void setRequiresAdvanceNotice(Boolean requiresAdvanceNotice) {
        this.requiresAdvanceNotice = requiresAdvanceNotice;
    }

    public Integer getAdvanceNoticeDays() {
        return advanceNoticeDays;
    }

    public void setAdvanceNoticeDays(Integer advanceNoticeDays) {
        this.advanceNoticeDays = advanceNoticeDays;
    }

    public Boolean getRequiresDocument() {
        return requiresDocument;
    }

    public void setRequiresDocument(Boolean requiresDocument) {
        this.requiresDocument = requiresDocument;
    }

    public Boolean getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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
