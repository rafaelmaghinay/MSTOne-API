package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductionAuditLogRepository extends JpaRepository<ProductionAuditLog, UUID> {

    List<ProductionAuditLog> findByProductionOrderIdOrderByTimestampDesc(UUID productionOrderId);

    List<ProductionAuditLog> findByEntityNameAndEntityIdOrderByTimestampDesc(String entityName, UUID entityId);
}
