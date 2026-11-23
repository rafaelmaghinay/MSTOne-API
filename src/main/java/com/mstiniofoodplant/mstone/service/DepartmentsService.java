package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.DepartmentRequest;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DepartmentsService {

    private final DepartmentRepository departmentRepository;

    public DepartmentsService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public Department createDepartment(DepartmentRequest request) {
        String deptName = request.getDeptName().trim();
        if (departmentRepository.findByDeptName(deptName).isPresent()) {
            throw new IllegalArgumentException("Department name already exists");
        }

        Department department = new Department();
        department.setDeptName(deptName);
        return departmentRepository.save(department);
    }

    @Transactional(readOnly = true)
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public void deleteDepartment(UUID id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        departmentRepository.delete(department);
    }
}
