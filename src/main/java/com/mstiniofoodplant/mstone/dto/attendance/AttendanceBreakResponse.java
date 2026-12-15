package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.model.AttendanceBreak;

import java.time.LocalDateTime;
import java.util.UUID;

public class AttendanceBreakResponse {
    private UUID id;
    private LocalDateTime breakOut;
    private LocalDateTime breakIn;
    private Integer durationMinutes;

    public AttendanceBreakResponse() {
    }

    public static AttendanceBreakResponse fromEntity(AttendanceBreak b) {
        if (b == null) return null;
        AttendanceBreakResponse dto = new AttendanceBreakResponse();
        dto.setId(b.getId());
        dto.setBreakOut(b.getBreakOut());
        dto.setBreakIn(b.getBreakIn());
        dto.setDurationMinutes(b.getDurationMinutes());
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public LocalDateTime getBreakOut() { return breakOut; }
    public void setBreakOut(LocalDateTime breakOut) { this.breakOut = breakOut; }
    public LocalDateTime getBreakIn() { return breakIn; }
    public void setBreakIn(LocalDateTime breakIn) { this.breakIn = breakIn; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
}
