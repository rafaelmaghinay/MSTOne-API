package com.mstiniofoodplant.mstone.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "stock_returns")
public class StockReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "return_number", length = 50, nullable = false, unique = true)
    private String returnNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issuance_id")
    private StockIssuance issuance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "returned_by_employee_id", nullable = false)
    private Employees returnedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_by_employee_id", nullable = false)
    private Employees receivedBy;

    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "stockReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StockReturnItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.returnDate == null) {
            this.returnDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addItem(StockReturnItem item) {
        items.add(item);
        item.setStockReturn(this);
    }

    public void removeItem(StockReturnItem item) {
        items.remove(item);
        item.setStockReturn(null);
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReturnNumber() {
        return returnNumber;
    }

    public void setReturnNumber(String returnNumber) {
        this.returnNumber = returnNumber;
    }

    public StockIssuance getIssuance() {
        return issuance;
    }

    public void setIssuance(StockIssuance issuance) {
        this.issuance = issuance;
    }

    public Employees getReturnedBy() {
        return returnedBy;
    }

    public void setReturnedBy(Employees returnedBy) {
        this.returnedBy = returnedBy;
    }

    public Employees getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(Employees receivedBy) {
        this.receivedBy = receivedBy;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<StockReturnItem> getItems() {
        return items;
    }

    public void setItems(List<StockReturnItem> items) {
        this.items = items;
    }
}
