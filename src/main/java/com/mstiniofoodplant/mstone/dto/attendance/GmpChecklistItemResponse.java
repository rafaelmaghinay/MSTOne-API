package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.model.GmpChecklistItem;

import java.util.UUID;

public class GmpChecklistItemResponse {
    private UUID id;
    private String code;
    private String label;
    private String description;
    private Integer displayOrder;
    private Boolean isActive;

    public GmpChecklistItemResponse() {
    }

    public static GmpChecklistItemResponse fromEntity(GmpChecklistItem item) {
        if (item == null) return null;
        GmpChecklistItemResponse dto = new GmpChecklistItemResponse();
        dto.setId(item.getId());
        dto.setCode(item.getCode());
        dto.setLabel(item.getLabel());
        dto.setDescription(item.getDescription());
        dto.setDisplayOrder(item.getDisplayOrder());
        dto.setIsActive(item.getIsActive());
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
