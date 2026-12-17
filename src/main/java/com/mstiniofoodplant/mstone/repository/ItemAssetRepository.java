package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.enums.AssetStatus;
import com.mstiniofoodplant.mstone.model.ItemAsset;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemAssetRepository extends JpaRepository<ItemAsset, UUID>, JpaSpecificationExecutor<ItemAsset> {
    Optional<ItemAsset> findByAssetTagIgnoreCase(String assetTag);
    boolean existsByAssetTagIgnoreCase(String assetTag);

    List<ItemAsset> findAllByItemId(UUID itemId);
    List<ItemAsset> findAllByAssetStatus(AssetStatus assetStatus);
    long countByAssetStatus(AssetStatus assetStatus);
    long countByCondition(AssetCondition condition);

    @Query("SELECT COUNT(a), " +
           "COALESCE(SUM(CASE WHEN a.assetStatus = com.mstiniofoodplant.mstone.enums.AssetStatus.AVAILABLE THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN a.assetStatus = com.mstiniofoodplant.mstone.enums.AssetStatus.ISSUED THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN a.assetStatus = com.mstiniofoodplant.mstone.enums.AssetStatus.UNDER_REPAIR THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN a.condition = com.mstiniofoodplant.mstone.enums.AssetCondition.DAMAGED THEN 1 ELSE 0 END), 0) " +
           "FROM ItemAsset a")
    List<Object[]> getAssetSummaryCounts();
    List<ItemAsset> findAllByAssignedToEmployeeId(UUID employeeId);
    List<ItemAsset> findAllByCurrentLocationId(UUID locationId);

    default List<ItemAsset> searchAssets(
            UUID itemId,
            AssetStatus status,
            UUID employeeId,
            UUID locationId,
            String search) {
        Specification<ItemAsset> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (itemId != null) {
                predicates.add(cb.equal(root.get("item").get("id"), itemId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("assetStatus"), status));
            }
            if (employeeId != null) {
                predicates.add(cb.equal(root.get("assignedToEmployee").get("id"), employeeId));
            }
            if (locationId != null) {
                predicates.add(cb.equal(root.get("currentLocation").get("id"), locationId));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("assetTag")), pattern),
                        cb.like(cb.lower(root.get("serialNumber")), pattern),
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("model")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return findAll(spec, Sort.by(Sort.Direction.ASC, "assetTag"));
    }
}
