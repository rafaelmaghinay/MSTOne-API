package com.mstiniofoodplant.mstone.dto.gate;

import com.mstiniofoodplant.mstone.dto.face.FaceEmbeddingEntryResponse;
import com.mstiniofoodplant.mstone.enums.GateDirection;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class GateRosterEntryResponse {
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private String departmentName;
    private String role;
    private String employmentStatus;
    private int faceEnrolledCount;
    private List<FaceEmbeddingEntryResponse> faceEmbeddings = Collections.emptyList();
    private GateDirection lastDirection;
    private LocalDateTime lastEventTimestamp;

    public GateRosterEntryResponse() {
    }

    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    public String getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String employmentStatus) { this.employmentStatus = employmentStatus; }
    public int getFaceEnrolledCount() { return faceEnrolledCount; }
    public void setFaceEnrolledCount(int faceEnrolledCount) { this.faceEnrolledCount = faceEnrolledCount; }
    public List<FaceEmbeddingEntryResponse> getFaceEmbeddings() { return faceEmbeddings; }
    public void setFaceEmbeddings(List<FaceEmbeddingEntryResponse> faceEmbeddings) {
        this.faceEmbeddings = faceEmbeddings != null ? faceEmbeddings : Collections.emptyList();
    }
    public GateDirection getLastDirection() { return lastDirection; }
    public void setLastDirection(GateDirection lastDirection) { this.lastDirection = lastDirection; }
    public LocalDateTime getLastEventTimestamp() { return lastEventTimestamp; }
    public void setLastEventTimestamp(LocalDateTime lastEventTimestamp) { this.lastEventTimestamp = lastEventTimestamp; }
}
