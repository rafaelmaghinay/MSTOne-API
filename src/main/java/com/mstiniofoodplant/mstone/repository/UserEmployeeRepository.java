package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.UserEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserEmployeeRepository extends JpaRepository<UserEmployee, UUID> {
    Optional<UserEmployee> findByUserId(UUID userId);
    Optional<UserEmployee> findByEmployeeId(UUID employeeId);
    boolean existsByUserId(UUID userId);
    boolean existsByEmployeeId(UUID employeeId);
    void deleteByUserId(UUID userId);
    void deleteByEmployeeId(UUID employeeId);
}
