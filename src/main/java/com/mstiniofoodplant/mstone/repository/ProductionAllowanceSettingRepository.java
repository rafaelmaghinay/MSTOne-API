package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.ProductionAllowanceSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductionAllowanceSettingRepository extends JpaRepository<ProductionAllowanceSetting, UUID> {

    Optional<ProductionAllowanceSetting> findByAllowanceType(String allowanceType);
}
