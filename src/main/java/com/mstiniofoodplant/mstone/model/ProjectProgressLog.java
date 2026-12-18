package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.ProjectLogEventType;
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
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "project_progress_logs")
public class ProjectProgressLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phase_id")
    private ProjectPhase phase;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", length = 40, nullable = false)
    private ProjectLogEventType eventType;

    @Column(name = "previous_percent", precision = 5, scale = 2)
    private BigDecimal previousPercent;

    @Column(name = "new_percent", precision = 5, scale = 2)
    private BigDecimal newPercent;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logged_by_employee_id")
    private Employees loggedBy;

    @Column(name = "logged_at", nullable = false)
    private LocalDateTime loggedAt;

    @PrePersist
    protected void onCreate() {
        if (loggedAt == null) loggedAt = LocalDateTime.now();
    }

    public ProjectProgressLog() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public ProjectPhase getPhase() {
        return phase;
    }

    public void setPhase(ProjectPhase phase) {
        this.phase = phase;
    }

    public ProjectLogEventType getEventType() {
        return eventType;
    }

    public void setEventType(ProjectLogEventType eventType) {
        this.eventType = eventType;
    }

    public BigDecimal getPreviousPercent() {
        return previousPercent;
    }

    public void setPreviousPercent(BigDecimal previousPercent) {
        this.previousPercent = previousPercent;
    }

    public BigDecimal getNewPercent() {
        return newPercent;
    }

    public void setNewPercent(BigDecimal newPercent) {
        this.newPercent = newPercent;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Employees getLoggedBy() {
        return loggedBy;
    }

    public void setLoggedBy(Employees loggedBy) {
        this.loggedBy = loggedBy;
    }

    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }

    public void setLoggedAt(LocalDateTime loggedAt) {
        this.loggedAt = loggedAt;
    }
}
