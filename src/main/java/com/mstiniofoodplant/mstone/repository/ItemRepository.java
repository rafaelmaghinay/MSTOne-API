package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.InventoryMovementType;
import com.mstiniofoodplant.mstone.enums.TrackingType;
import com.mstiniofoodplant.mstone.model.InventoryBalance;
import com.mstiniofoodplant.mstone.model.InventoryMovement;
import com.mstiniofoodplant.mstone.model.Item;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemRepository extends JpaRepository<Item, UUID>, JpaSpecificationExecutor<Item> {
    Optional<Item> findByItemCodeIgnoreCase(String itemCode);
    boolean existsByItemCodeIgnoreCase(String itemCode);

    List<Item> findAllByCategoryId(UUID categoryId);
    List<Item> findAllByTrackingType(TrackingType trackingType);
    @EntityGraph(attributePaths = {"category", "unit"})
    List<Item> findAllByIsActive(Boolean isActive);
    long countByIsActive(Boolean isActive);
    List<Item> findAllByOrderByItemCodeAsc();

    @Override
    @EntityGraph(attributePaths = {"category", "unit"})
    Page<Item> findAll(Specification<Item> spec, Pageable pageable);

    default Specification<Item> buildSearchSpecification(
            UUID categoryId,
            TrackingType trackingType,
            Boolean isActive,
            String search,
            Boolean lowStockOnly) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (trackingType != null) {
                predicates.add(cb.equal(root.get("trackingType"), trackingType));
            }
            if (isActive != null) {
                predicates.add(cb.equal(root.get("isActive"), isActive));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("itemCode")), pattern),
                        cb.like(cb.lower(root.get("itemName")), pattern),
                        cb.and(
                                cb.isNotNull(root.get("description")),
                                cb.like(cb.lower(root.get("description")), pattern)
                        )
                ));
            }
            if (Boolean.TRUE.equals(lowStockOnly) && query != null) {
                Subquery<BigDecimal> onHandSubquery = query.subquery(BigDecimal.class);
                Root<InventoryBalance> balanceRoot = onHandSubquery.from(InventoryBalance.class);
                onHandSubquery.select(cb.coalesce(cb.sum(balanceRoot.get("quantityOnHand")), BigDecimal.ZERO));
                onHandSubquery.where(cb.equal(balanceRoot.get("item").get("id"), root.get("id")));

                predicates.add(cb.greaterThan(root.get("minimumStock"), BigDecimal.ZERO));
                predicates.add(cb.lessThanOrEqualTo(onHandSubquery, root.get("minimumStock")));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    default List<Item> searchItems(
            UUID categoryId,
            TrackingType trackingType,
            Boolean isActive,
            String search) {
        return findAll(
                buildSearchSpecification(categoryId, trackingType, isActive, search, null),
                Sort.by(Sort.Direction.ASC, "itemCode")
        );
    }

    default Page<Item> searchItemsPaged(
            UUID categoryId,
            TrackingType trackingType,
            Boolean isActive,
            String search,
            Boolean lowStockOnly,
            Pageable pageable) {
        return findAll(
                buildSearchSpecification(categoryId, trackingType, isActive, search, lowStockOnly),
                pageable
        );
    }

    default Page<Item> searchItemsPagedByAvailableQuantity(
            UUID categoryId,
            TrackingType trackingType,
            Boolean isActive,
            String search,
            Boolean lowStockOnly,
            boolean descending,
            Pageable pageable) {
        Specification<Item> baseSpec = buildSearchSpecification(
                categoryId, trackingType, isActive, search, lowStockOnly);
        Specification<Item> orderedSpec = (root, query, cb) -> {
            Predicate predicate = baseSpec.toPredicate(root, query, cb);
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                Subquery<BigDecimal> availableSubquery = query.subquery(BigDecimal.class);
                Root<InventoryBalance> balanceRoot = availableSubquery.from(InventoryBalance.class);
                availableSubquery.select(
                        cb.coalesce(
                                cb.sum(cb.diff(balanceRoot.get("quantityOnHand"), balanceRoot.get("quantityReserved"))),
                                BigDecimal.ZERO
                        )
                );
                availableSubquery.where(cb.equal(balanceRoot.get("item").get("id"), root.get("id")));
                query.orderBy(
                        descending ? cb.desc(availableSubquery) : cb.asc(availableSubquery),
                        cb.asc(root.get("itemCode"))
                );
            }
            return predicate;
        };
        return findAll(orderedSpec, pageable);
    }

    default Page<Item> searchItemsPagedByOnHandQuantity(
            UUID categoryId,
            TrackingType trackingType,
            Boolean isActive,
            String search,
            Boolean lowStockOnly,
            boolean descending,
            Pageable pageable) {
        Specification<Item> baseSpec = buildSearchSpecification(
                categoryId, trackingType, isActive, search, lowStockOnly);
        Specification<Item> orderedSpec = (root, query, cb) -> {
            Predicate predicate = baseSpec.toPredicate(root, query, cb);
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                Subquery<BigDecimal> onHandSubquery = query.subquery(BigDecimal.class);
                Root<InventoryBalance> balanceRoot = onHandSubquery.from(InventoryBalance.class);
                onHandSubquery.select(
                        cb.coalesce(cb.sum(balanceRoot.get("quantityOnHand")), BigDecimal.ZERO)
                );
                onHandSubquery.where(cb.equal(balanceRoot.get("item").get("id"), root.get("id")));
                query.orderBy(
                        descending ? cb.desc(onHandSubquery) : cb.asc(onHandSubquery),
                        cb.asc(root.get("itemCode"))
                );
            }
            return predicate;
        };
        return findAll(orderedSpec, pageable);
    }

    default Page<Item> searchItemsPagedByLastStockAdded(
            UUID categoryId,
            TrackingType trackingType,
            Boolean isActive,
            String search,
            Boolean lowStockOnly,
            boolean descending,
            Pageable pageable) {
        Specification<Item> baseSpec = buildSearchSpecification(
                categoryId, trackingType, isActive, search, lowStockOnly);
        LocalDateTime epochFallback = LocalDateTime.of(1970, 1, 1, 0, 0);
        Specification<Item> orderedSpec = (root, query, cb) -> {
            Predicate predicate = baseSpec.toPredicate(root, query, cb);
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                Subquery<LocalDateTime> lastAddedSubquery = query.subquery(LocalDateTime.class);
                Root<InventoryMovement> mvRoot = lastAddedSubquery.from(InventoryMovement.class);
                lastAddedSubquery.select(
                        cb.coalesce(cb.greatest(mvRoot.<LocalDateTime>get("movementDate")), epochFallback)
                );
                Predicate inboundType = mvRoot.get("movementType").in(
                        InventoryMovementType.RECEIPT,
                        InventoryMovementType.OPENING_STOCK,
                        InventoryMovementType.RETURN,
                        InventoryMovementType.PROJECT_RETURN
                );
                Predicate positiveAdjustment = cb.and(
                        cb.equal(mvRoot.get("movementType"), InventoryMovementType.ADJUSTMENT),
                        cb.isNotNull(mvRoot.get("toLocation"))
                );
                lastAddedSubquery.where(
                        cb.equal(mvRoot.get("item").get("id"), root.get("id")),
                        cb.or(inboundType, positiveAdjustment)
                );
                query.orderBy(
                        descending ? cb.desc(lastAddedSubquery) : cb.asc(lastAddedSubquery),
                        cb.asc(root.get("itemCode"))
                );
            }
            return predicate;
        };
        return findAll(orderedSpec, pageable);
    }
}
