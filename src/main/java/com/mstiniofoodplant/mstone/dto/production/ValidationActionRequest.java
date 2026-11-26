package com.mstiniofoodplant.mstone.dto.production;

public class ValidationActionRequest {

    private String comments;

    public ValidationActionRequest() {
    }

    public ValidationActionRequest(String comments) {
        this.comments = comments;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
