package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.Employees;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeesRepository extends JpaRepository<Employees, UUID> {
    Optional<Employees> findByEmail(String email);

    Optional<Employees> findByEmailIgnoreCase(String email);

    Optional<Employees> findByQrToken(String qrToken);

    Optional<Employees> findByGateQrToken(String gateQrToken);
    Optional<Employees> findByEmployeeNumberIgnoreCase(String employeeNumber);

    boolean existsByEmployeeNumberIgnoreCase(String employeeNumber);

    long countByEmploymentStatusIgnoreCase(String employmentStatus);
    List<Employees> findByEmploymentStatusIgnoreCaseOrderByEmployeeNumberAsc(String employmentStatus);

    @Query("SELECT e.employeeNumber FROM Employees e WHERE e.employeeNumber IS NOT NULL")
    List<String> findAllEmployeeNumbers();
}
