package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.EmployeeCreateRequest;
import com.mstiniofoodplant.mstone.dto.EmployeeResponse;
import com.mstiniofoodplant.mstone.dto.EmployeeUpdateRequest;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.repository.DepartmentRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EmployeesService {
    private final EmployeesRepository employeesRepository;
    private final DepartmentRepository departmentRepository;
    private final UserEmployeeService userEmployeeService;

    public EmployeesService(
            EmployeesRepository employeesRepository,
            DepartmentRepository departmentRepository,
            UserEmployeeService userEmployeeService) {
        this.employeesRepository = employeesRepository;
        this.departmentRepository = departmentRepository;
        this.userEmployeeService = userEmployeeService;
    }

    @Transactional
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        Employees employee = new Employees();
        LocalDateTime now = LocalDateTime.now();
        employee.setEmployeeNumber(request.getEmployeeNumber().trim());
        employee.setFirstName(request.getFirstName().trim());
        employee.setMiddleName(request.getMiddleName() == null ? "" : request.getMiddleName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(request.getEmail().trim());
        employee.setContactNumber(request.getContactNumber() == null
                ? null
                : request.getContactNumber().trim());
        employee.setDepartment(resolveDepartment(request.getDepartmentId()));
        employee.setRole(request.getRole().trim());
        employee.setHireDate(request.getHireDate() == null ? LocalDate.now() : request.getHireDate());
        employee.setEmploymentStatus(
                request.getEmploymentStatus() == null || request.getEmploymentStatus().trim().isEmpty()
                ? "ACTIVE"
                : request.getEmploymentStatus().trim());
        if (request.getEmploymentClassification() != null) {
            employee.setEmploymentClassification(request.getEmploymentClassification().trim());
        }
        if (request.getSsNumber() != null) {
            employee.setSsNumber(request.getSsNumber().trim());
        }
        if (request.getTin() != null) {
            employee.setTin(request.getTin().trim());
        }
        if (request.getPhilhealthNumber() != null) {
            employee.setPhilhealthNumber(request.getPhilhealthNumber().trim());
        }
        employee.setCreatedAt(now);
        employee.setUpdatedAt(now);
        employee = employeesRepository.save(employee);

        // Automatically link user_employees if user account with matching email exists
        if (employee.getEmail() != null && !employee.getEmail().trim().isEmpty()) {
            userEmployeeService.autoLinkEmployeeToUserByEmail(employee.getId(), employee.getEmail().trim());
        }

        return toResponse(employee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeesRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(UUID id) {
        Employees employee = employeesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        return toResponse(employee);
    }

    @Transactional
    public EmployeeResponse updateEmployee(UUID id, EmployeeUpdateRequest request) {
        Employees employee = employeesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        employee.setEmployeeNumber(request.getEmployeeNumber().trim());
        employee.setFirstName(request.getFirstName().trim());
        employee.setMiddleName(request.getMiddleName() == null ? "" : request.getMiddleName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(request.getEmail().trim());
        employee.setContactNumber(request.getContactNumber() == null
                ? null
                : request.getContactNumber().trim());
        employee.setDepartment(resolveDepartment(request.getDepartmentId()));
        employee.setRole(request.getRole().trim());
        if (request.getHireDate() != null) {
            employee.setHireDate(request.getHireDate());
        }
        if (request.getEmploymentStatus() != null) {
            employee.setEmploymentStatus(request.getEmploymentStatus().trim());
        }
        if (request.getEmploymentClassification() != null) {
            employee.setEmploymentClassification(request.getEmploymentClassification().trim());
        }
        if (request.getSsNumber() != null) {
            employee.setSsNumber(request.getSsNumber().trim());
        }
        if (request.getTin() != null) {
            employee.setTin(request.getTin().trim());
        }
        if (request.getPhilhealthNumber() != null) {
            employee.setPhilhealthNumber(request.getPhilhealthNumber().trim());
        }
        employee.setUpdatedAt(LocalDateTime.now());
        employeesRepository.save(employee);

        return toResponse(employee);
    }

    @Transactional
    public void deleteEmployee(UUID id) {
        Employees employee = employeesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        userEmployeeService.unlinkEmployee(id);
        employeesRepository.delete(employee);
    }

    private EmployeeResponse toResponse(Employees employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeNumber(),
                employee.getFirstName(),
                employee.getMiddleName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDeptName(),
                employee.getHireDate(),
                employee.getEmploymentStatus(),
                employee.getCreatedAt(),
                employee.getUpdatedAt(),
                employee.getRole(),
                employee.getContactNumber(),
                employee.getEmploymentClassification(),
                employee.getSsNumber(),
                employee.getTin(),
                employee.getPhilhealthNumber());
    }

    private Department resolveDepartment(UUID departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));
    }
}
