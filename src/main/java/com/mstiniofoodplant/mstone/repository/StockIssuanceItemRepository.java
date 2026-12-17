package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.enums.StockIssuanceStatus;
import com.mstiniofoodplant.mstone.model.StockIssuanceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface StockIssuanceItemRepository extends JpaRepository<StockIssuanceItem, UUID> {
    List<StockIssuanceItem> findAllByIssuanceId(UUID issuanceId);
    List<StockIssuanceItem> findAllByAssetId(UUID assetId);

    @Query("SELECT YEAR(sii.issuance.issuanceDate), MONTH(sii.issuance.issuanceDate), " +
           "COALESCE(SUM(sii.quantityIssued), 0), " +
           "COALESCE(SUM(sii.quantityIssued * COALESCE(sii.item.unitCost, 0)), 0) " +
           "FROM StockIssuanceItem sii " +
           "WHERE sii.issuance.status NOT IN :excludedStatuses AND sii.issuance.issuanceDate >= :fromDate " +
           "GROUP BY YEAR(sii.issuance.issuanceDate), MONTH(sii.issuance.issuanceDate)")
    List<Object[]> aggregateMonthlyIssuanceQuantitiesAndAmounts(
            @Param("excludedStatuses") List<StockIssuanceStatus> excludedStatuses,
            @Param("fromDate") LocalDate fromDate);
}
