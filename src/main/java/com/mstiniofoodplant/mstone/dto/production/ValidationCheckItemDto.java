package com.mstiniofoodplant.mstone.dto.production;

public class ValidationCheckItemDto {

    private String checkKey;
    private String checkName;
    private String status; // PASS, WARN, FAIL, INFO
    private String message;
    private String severity; // INFO, WARNING, CRITICAL

    public ValidationCheckItemDto() {
    }

    public ValidationCheckItemDto(String checkKey, String checkName, String status, String message, String severity) {
        this.checkKey = checkKey;
        this.checkName = checkName;
        this.status = status;
        this.message = message;
        this.severity = severity;
    }

    public String getCheckKey() {
        return checkKey;
    }

    public void setCheckKey(String checkKey) {
        this.checkKey = checkKey;
    }

    public String getCheckName() {
        return checkName;
    }

    public void setCheckName(String checkName) {
        this.checkName = checkName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}
