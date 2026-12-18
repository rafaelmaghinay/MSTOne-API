package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.ProjectCategory;
import com.mstiniofoodplant.mstone.enums.ProjectStatus;
import com.mstiniofoodplant.mstone.model.Project;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID>, JpaSpecificationExecutor<Project> {

    boolean existsByProjectCodeIgnoreCase(String projectCode);

    long countByProjectCodeStartingWith(String prefix);

    @EntityGraph(attributePaths = {"projectLead", "department", "inspectedBy", "createdBy"})
    Optional<Project> findWithDetailsById(UUID id);

    @Override
    @EntityGraph(attributePaths = {"projectLead", "department", "inspectedBy"})
    Page<Project> findAll(Specification<Project> spec, Pageable pageable);

    @Query("SELECT COUNT(p), " +
           "COALESCE(SUM(CASE WHEN p.status IN (com.mstiniofoodplant.mstone.enums.ProjectStatus.PLANNING, com.mstiniofoodplant.mstone.enums.ProjectStatus.IN_PROGRESS, com.mstiniofoodplant.mstone.enums.ProjectStatus.ON_HOLD) THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN p.status = com.mstiniofoodplant.mstone.enums.ProjectStatus.IN_PROGRESS THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN p.status = com.mstiniofoodplant.mstone.enums.ProjectStatus.COMPLETED THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(p.estimatedBudget), 0) " +
           "FROM Project p WHERE p.status <> com.mstiniofoodplant.mstone.enums.ProjectStatus.CANCELLED")
    List<Object[]> getProjectsOverviewCounts();

    default Specification<Project> buildFilterSpecification(
            ProjectStatus status,
            ProjectCategory category,
            UUID leadEmployeeId,
            String search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (leadEmployeeId != null) {
                predicates.add(cb.equal(root.get("projectLead").get("id"), leadEmployeeId));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("projectCode")), pattern),
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("locationArea")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    default Page<Project> searchProjectsPaged(
            ProjectStatus status,
            ProjectCategory category,
            UUID leadEmployeeId,
            String search,
            Pageable pageable) {
        return findAll(buildFilterSpecification(status, category, leadEmployeeId, search), pageable);
    }
}
