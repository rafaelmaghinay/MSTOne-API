package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProjectPhase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectPhaseRepository extends JpaRepository<ProjectPhase, UUID> {

    List<ProjectPhase> findAllByProjectIdOrderByPhaseOrderAscCreatedAtAsc(UUID projectId);

    @Query("SELECT pp.project.id, COUNT(pp), " +
           "COALESCE(SUM(CASE WHEN pp.progressPercent >= 100 THEN 1 ELSE 0 END), 0) " +
           "FROM ProjectPhase pp WHERE pp.project.id IN :projectIds GROUP BY pp.project.id")
    List<Object[]> countPhasesByProjectIds(@Param("projectIds") List<UUID> projectIds);
}
