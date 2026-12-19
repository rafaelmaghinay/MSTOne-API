package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.EmployeeFaceEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeFaceEmbeddingRepository extends JpaRepository<EmployeeFaceEmbedding, UUID> {

    List<EmployeeFaceEmbedding> findByEmployeeIdAndIsActiveTrueOrderByEnrolledAtAsc(UUID employeeId);

    List<EmployeeFaceEmbedding> findByIsActiveTrueOrderByEmployeeIdAscEnrolledAtAsc();

    @Query("SELECT e FROM EmployeeFaceEmbedding e " +
           "WHERE e.isActive = true AND e.employee.id IN :employeeIds " +
           "ORDER BY e.employee.id ASC, e.enrolledAt ASC")
    List<EmployeeFaceEmbedding> findActiveByEmployeeIds(@Param("employeeIds") List<UUID> employeeIds);

    @Query("SELECT e FROM EmployeeFaceEmbedding e " +
           "WHERE e.isActive = true AND e.updatedAt >= :since " +
           "ORDER BY e.employee.id ASC, e.enrolledAt ASC")
    List<EmployeeFaceEmbedding> findActiveUpdatedSince(@Param("since") LocalDateTime since);

    @Query("SELECT DISTINCT e.employee.id FROM EmployeeFaceEmbedding e " +
           "WHERE e.updatedAt >= :since")
    List<UUID> findEmployeeIdsUpdatedSince(@Param("since") LocalDateTime since);

    @Query("SELECT e.employee.id, COUNT(e), MAX(e.enrolledAt) " +
           "FROM EmployeeFaceEmbedding e " +
           "WHERE e.isActive = true " +
           "GROUP BY e.employee.id")
    List<Object[]> summarizeActiveEmbeddingsByEmployee();
}
