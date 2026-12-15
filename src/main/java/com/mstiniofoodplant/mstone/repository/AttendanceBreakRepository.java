package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.AttendanceBreak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceBreakRepository extends JpaRepository<AttendanceBreak, UUID> {
    List<AttendanceBreak> findByAttendanceIdOrderByBreakOutAsc(UUID attendanceId);
    List<AttendanceBreak> findByAttendanceIdInOrderByBreakOutAsc(List<UUID> attendanceIds);
    Optional<AttendanceBreak> findFirstByAttendanceIdAndBreakInIsNullOrderByBreakOutDesc(UUID attendanceId);
}
