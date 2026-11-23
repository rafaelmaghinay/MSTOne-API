package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.UnitOfMeasure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UnitOfMeasureRepository extends JpaRepository<UnitOfMeasure, UUID> {
    Optional<UnitOfMeasure> findByUnitCodeIgnoreCase(String unitCode);
    boolean existsByUnitCodeIgnoreCase(String unitCode);
    List<UnitOfMeasure> findAllByIsActiveOrderByUnitNameAsc(Boolean isActive);
    List<UnitOfMeasure> findAllByOrderByUnitNameAsc();
}
