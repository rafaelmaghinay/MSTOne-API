package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProjectMaterialRequestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectMaterialRequestItemRepository extends JpaRepository<ProjectMaterialRequestItem, UUID> {

    /**
     * Batched material cost & unreturned borrowed asset summary per project (for paginated list view).
     * Consumable cost only counts QUANTITY items (asset IS NULL); borrowed INDIVIDUAL tools do not inflate material cost.
     * Columns: [projectId, consumedCost, returnedCredit, borrowedAssetsOutCount]
     */
    @Query("SELECT i.request.project.id, " +
           "COALESCE(SUM(CASE WHEN i.asset IS NULL THEN i.releasedQuantity * i.unitCostSnapshot ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN i.asset IS NULL THEN i.returnedQuantity * i.unitCostSnapshot ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN i.asset IS NOT NULL AND i.releasedQuantity > i.returnedQuantity THEN 1 ELSE 0 END), 0) " +
           "FROM ProjectMaterialRequestItem i " +
           "WHERE i.request.project.id IN :projectIds " +
           "AND i.request.status IN (" +
           "  com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.RELEASED, " +
           "  com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.PARTIALLY_RETURNED, " +
           "  com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.RETURNED" +
           ") " +
           "GROUP BY i.request.project.id")
    List<Object[]> aggregateCostsAndBorrowedAssetsByProjectIds(@Param("projectIds") List<UUID> projectIds);

    /**
     * Overall net material cost and active borrowed assets across all non-cancelled projects (for hub summary).
     * Columns: [consumedCost, returnedCredit, borrowedAssetsOutCount]
     */
    @Query("SELECT " +
           "COALESCE(SUM(CASE WHEN i.asset IS NULL THEN i.releasedQuantity * i.unitCostSnapshot ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN i.asset IS NULL THEN i.returnedQuantity * i.unitCostSnapshot ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN i.asset IS NOT NULL AND i.releasedQuantity > i.returnedQuantity THEN 1 ELSE 0 END), 0) " +
           "FROM ProjectMaterialRequestItem i " +
           "WHERE i.request.project.status <> com.mstiniofoodplant.mstone.enums.ProjectStatus.CANCELLED " +
           "AND i.request.status IN (" +
           "  com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.RELEASED, " +
           "  com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.PARTIALLY_RETURNED, " +
           "  com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.RETURNED" +
           ")")
    List<Object[]> aggregateGlobalCostsAndBorrowedAssets();

    @Query("SELECT COUNT(i) FROM ProjectMaterialRequestItem i " +
           "WHERE i.request.project.id = :projectId " +
           "AND i.asset IS NOT NULL " +
           "AND i.releasedQuantity > i.returnedQuantity " +
           "AND i.request.status IN (" +
           "  com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.RELEASED, " +
           "  com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus.PARTIALLY_RETURNED" +
           ")")
    long countUnreturnedBorrowedAssetsByProjectId(@Param("projectId") UUID projectId);
}
