package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionReviewAction;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProductionOrderReviewResponse {

    private UUID id;
    private UUID reviewerId;
    private String reviewerName;
    private ProductionReviewAction action;
    private String comments;
    private LocalDateTime reviewedAt;

    public ProductionOrderReviewResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(UUID reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public ProductionReviewAction getAction() {
        return action;
    }

    public void setAction(ProductionReviewAction action) {
        this.action = action;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
