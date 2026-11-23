package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.UserEmployee;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.UserEmployeeRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserEmployeeService {

    private final UserEmployeeRepository userEmployeeRepository;
    private final UsersRepository usersRepository;
    private final EmployeesRepository employeesRepository;

    public UserEmployeeService(
            UserEmployeeRepository userEmployeeRepository,
            UsersRepository usersRepository,
            EmployeesRepository employeesRepository) {
        this.userEmployeeRepository = userEmployeeRepository;
        this.usersRepository = usersRepository;
        this.employeesRepository = employeesRepository;
    }

    /**
     * Links a login user account to an employee profile (1-to-1).
     */
    @Transactional
    public UserEmployee linkUserToEmployee(UUID userId, UUID employeeId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Employees employee = employeesRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        if (userEmployeeRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException("User account is already linked to an employee");
        }
        if (userEmployeeRepository.existsByEmployeeId(employeeId)) {
            throw new IllegalArgumentException("Employee is already linked to a user account");
        }

        UserEmployee mapping = new UserEmployee(user.getId(), employee.getId());
        return userEmployeeRepository.save(mapping);
    }

    /**
     * Resolves the employee profile corresponding to an authenticated user ID.
     */
    @Transactional(readOnly = true)
    public Optional<Employees> getEmployeeByUserId(UUID userId) {
        return userEmployeeRepository.findByUserId(userId)
                .flatMap(mapping -> employeesRepository.findById(mapping.getEmployeeId()));
    }

    /**
     * Finds an employee linked to the user. If not linked, attempts to auto-link
     * by matching the provided user email against the employees table.
     */
    @Transactional
    public Optional<Employees> findOrAutoLinkEmployee(UUID userId, String email) {
        if (userId == null) {
            return Optional.empty();
        }
        Optional<Employees> existing = getEmployeeByUserId(userId);
        if (existing.isPresent()) {
            return existing;
        }
        if (email != null && !email.trim().isEmpty()) {
            Optional<Employees> empByEmail = employeesRepository.findByEmailIgnoreCase(email.trim())
                    .or(() -> employeesRepository.findByEmail(email.trim()));
            if (empByEmail.isPresent()) {
                Employees emp = empByEmail.get();
                if (!userEmployeeRepository.existsByUserId(userId) && !userEmployeeRepository.existsByEmployeeId(emp.getId())) {
                    userEmployeeRepository.save(new UserEmployee(userId, emp.getId()));
                    return Optional.of(emp);
                }
                if (userEmployeeRepository.findByUserId(userId).map(ue -> ue.getEmployeeId().equals(emp.getId())).orElse(false)) {
                    return Optional.of(emp);
                }
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    /**
     * Auto-links an employee to a user account if a user with the same email exists
     * and neither is already linked.
     */
    @Transactional
    public void autoLinkEmployeeToUserByEmail(UUID employeeId, String email) {
        if (employeeId == null || email == null || email.trim().isEmpty()) {
            return;
        }
        if (userEmployeeRepository.existsByEmployeeId(employeeId)) {
            return;
        }
        Optional<Users> userByEmail = usersRepository.findByEmailIgnoreCase(email.trim())
                .or(() -> usersRepository.findByEmail(email.trim()));
        if (userByEmail.isPresent()) {
            Users user = userByEmail.get();
            if (!userEmployeeRepository.existsByUserId(user.getId())) {
                userEmployeeRepository.save(new UserEmployee(user.getId(), employeeId));
            }
        }
    }

    /**
     * Resolves the user account corresponding to an employee ID.
     */
    @Transactional(readOnly = true)
    public Optional<Users> getUserByEmployeeId(UUID employeeId) {
        return userEmployeeRepository.findByEmployeeId(employeeId)
                .flatMap(mapping -> usersRepository.findById(mapping.getUserId()));
    }

    /**
     * Removes the link between user and employee.
     */
    @Transactional
    public void unlinkUser(UUID userId) {
        userEmployeeRepository.deleteByUserId(userId);
    }

    /**
     * Removes the link between employee and user.
     */
    @Transactional
    public void unlinkEmployee(UUID employeeId) {
        userEmployeeRepository.deleteByEmployeeId(employeeId);
    }
}
