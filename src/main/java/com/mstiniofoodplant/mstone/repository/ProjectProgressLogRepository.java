package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProjectProgressLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectProgressLogRepository extends JpaRepository<ProjectProgressLog, UUID> {

    @EntityGraph(attributePaths = {"phase", "loggedBy"})
    @Query("SELECT l FROM ProjectProgressLog l WHERE l.project.id = :projectId ORDER BY l.loggedAt DESC")
    List<ProjectProgressLog> findRecentByProjectId(@Param("projectId") UUID projectId, Pageable pageable);
}
