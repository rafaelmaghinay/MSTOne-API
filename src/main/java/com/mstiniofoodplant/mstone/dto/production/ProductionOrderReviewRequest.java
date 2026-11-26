package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionReviewAction;
import jakarta.validation.constraints.NotNull;

public class ProductionOrderReviewRequest {

    @NotNull(message = "Review action is required")
    private ProductionReviewAction action;

    private String comments;

    public ProductionOrderReviewRequest() {
    }

    public ProductionOrderReviewRequest(ProductionReviewAction action, String comments) {
        this.action = action;
        this.comments = comments;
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
}
