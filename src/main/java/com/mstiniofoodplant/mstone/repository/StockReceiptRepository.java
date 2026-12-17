package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.StockReceiptStatus;
import com.mstiniofoodplant.mstone.model.StockReceipt;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockReceiptRepository extends JpaRepository<StockReceipt, UUID>, JpaSpecificationExecutor<StockReceipt> {
    Optional<StockReceipt> findByReceiptNumberIgnoreCase(String receiptNumber);
    boolean existsByReceiptNumberIgnoreCase(String receiptNumber);

    long countByReceiptNumberStartingWith(String prefix);

    @Query("SELECT YEAR(r.deliveryDate), MONTH(r.deliveryDate), COUNT(r), COALESCE(SUM(r.totalAmount), 0) " +
           "FROM StockReceipt r " +
           "WHERE r.status = :status AND r.deliveryDate >= :fromDate " +
           "GROUP BY YEAR(r.deliveryDate), MONTH(r.deliveryDate)")
    List<Object[]> aggregateMonthlyReceipts(
            @Param("status") StockReceiptStatus status,
            @Param("fromDate") LocalDate fromDate);

    @Override
    @EntityGraph(attributePaths = {"warehouse", "receivedBy", "purchasedBy"})
    Page<StockReceipt> findAll(Specification<StockReceipt> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"warehouse", "receivedBy", "purchasedBy"})
    List<StockReceipt> findAll(Specification<StockReceipt> spec, Sort sort);

    default Specification<StockReceipt> buildFilterSpecification(
            StockReceiptStatus status,
            UUID warehouseId,
            String supplierName,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (warehouseId != null) {
                predicates.add(cb.equal(root.get("warehouse").get("id"), warehouseId));
            }
            if (supplierName != null && !supplierName.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("supplierName")), "%" + supplierName.trim().toLowerCase() + "%"));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("deliveryDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("deliveryDate"), endDate));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("receiptNumber")), pattern),
                        cb.like(cb.lower(root.get("supplierName")), pattern),
                        cb.like(cb.lower(root.get("purchaseOrderNumber")), pattern),
                        cb.like(cb.lower(root.get("deliveryReceiptNumber")), pattern),
                        cb.like(cb.lower(root.get("invoiceNumber")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    default List<StockReceipt> searchReceipts(
            StockReceiptStatus status,
            UUID warehouseId,
            String supplierName,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        Specification<StockReceipt> spec = buildFilterSpecification(
                status, warehouseId, supplierName, startDate, endDate, search);
        Sort sort = Sort.by(Sort.Direction.DESC, "deliveryDate", "createdAt");
        return findAll(spec, sort);
    }

    default Page<StockReceipt> searchReceiptsPaged(
            StockReceiptStatus status,
            UUID warehouseId,
            String supplierName,
            LocalDate startDate,
            LocalDate endDate,
            String search,
            Pageable pageable) {
        Specification<StockReceipt> spec = buildFilterSpecification(
                status, warehouseId, supplierName, startDate, endDate, search);
        return findAll(spec, pageable);
    }
}
