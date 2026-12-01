package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductionDashboardResponse {

    private String resolvedDashboardRole; // LINE_LEADER, QA, SUPERVISOR, EXECUTIVE
    private String userPrimaryRole;
    private List<String> availableViews = new ArrayList<>();

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate referenceDate;

    private LineLeaderDashboardResponse lineLeaderDashboard;
    private QaDashboardResponse qaDashboard;
    private SupervisorDashboardResponse supervisorDashboard;
    private ExecutiveDashboardResponse executiveDashboard;

    public ProductionDashboardResponse() {
    }

    public String getResolvedDashboardRole() {
        return resolvedDashboardRole;
    }

    public void setResolvedDashboardRole(String resolvedDashboardRole) {
        this.resolvedDashboardRole = resolvedDashboardRole;
    }

    public String getUserPrimaryRole() {
        return userPrimaryRole;
    }

    public void setUserPrimaryRole(String userPrimaryRole) {
        this.userPrimaryRole = userPrimaryRole;
    }

    public List<String> getAvailableViews() {
        return availableViews;
    }

    public void setAvailableViews(List<String> availableViews) {
        this.availableViews = availableViews;
    }

    public LocalDate getReferenceDate() {
        return referenceDate;
    }

    public void setReferenceDate(LocalDate referenceDate) {
        this.referenceDate = referenceDate;
    }

    public LineLeaderDashboardResponse getLineLeaderDashboard() {
        return lineLeaderDashboard;
    }

    public void setLineLeaderDashboard(LineLeaderDashboardResponse lineLeaderDashboard) {
        this.lineLeaderDashboard = lineLeaderDashboard;
    }

    public QaDashboardResponse getQaDashboard() {
        return qaDashboard;
    }

    public void setQaDashboard(QaDashboardResponse qaDashboard) {
        this.qaDashboard = qaDashboard;
    }

    public SupervisorDashboardResponse getSupervisorDashboard() {
        return supervisorDashboard;
    }

    public void setSupervisorDashboard(SupervisorDashboardResponse supervisorDashboard) {
        this.supervisorDashboard = supervisorDashboard;
    }

    public ExecutiveDashboardResponse getExecutiveDashboard() {
        return executiveDashboard;
    }

    public void setExecutiveDashboard(ExecutiveDashboardResponse executiveDashboard) {
        this.executiveDashboard = executiveDashboard;
    }
}
