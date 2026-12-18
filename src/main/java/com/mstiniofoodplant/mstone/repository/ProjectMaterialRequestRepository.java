package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus;
import com.mstiniofoodplant.mstone.model.ProjectMaterialRequest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectMaterialRequestRepository extends JpaRepository<ProjectMaterialRequest, UUID> {

    boolean existsByRequestNumberIgnoreCase(String requestNumber);

    long countByRequestNumberStartingWith(String prefix);

    long countByStatus(ProjectMaterialRequestStatus status);

    @EntityGraph(attributePaths = {"project", "phase", "requestedBy", "releasedBy", "items", "items.item", "items.item.unit", "items.asset", "items.location", "items.returnLocation"})
    Optional<ProjectMaterialRequest> findWithDetailsById(UUID id);

    @EntityGraph(attributePaths = {"project", "phase", "requestedBy", "releasedBy", "items", "items.item", "items.item.unit", "items.asset", "items.location", "items.returnLocation"})
    List<ProjectMaterialRequest> findAllByProjectIdOrderByRequestedAtDesc(UUID projectId);

    @EntityGraph(attributePaths = {"project", "phase", "requestedBy", "releasedBy", "items", "items.item", "items.item.unit", "items.asset", "items.location", "items.returnLocation"})
    List<ProjectMaterialRequest> findAllByStatusOrderByRequestedAtAsc(ProjectMaterialRequestStatus status);

    @Query("SELECT r.project.id, COUNT(r) FROM ProjectMaterialRequest r " +
           "WHERE r.project.id IN :projectIds AND r.status = com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.REQUESTED " +
           "GROUP BY r.project.id")
    List<Object[]> countPendingRequestsByProjectIds(@Param("projectIds") List<UUID> projectIds);
}
