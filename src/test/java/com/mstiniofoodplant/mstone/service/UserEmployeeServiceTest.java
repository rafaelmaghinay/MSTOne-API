package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.UserEmployee;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.UserEmployeeRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserEmployeeServiceTest {

    @Mock
    private UserEmployeeRepository userEmployeeRepository;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @InjectMocks
    private UserEmployeeService userEmployeeService;

    private UUID userId;
    private UUID employeeId;
    private final String email = "developer@mstone.local";

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        employeeId = UUID.randomUUID();
    }

    @Test
    void findOrAutoLinkEmployee_AlreadyLinked_ReturnsExistingEmployee() {
        UserEmployee ue = new UserEmployee(userId, employeeId);
        Employees employee = new Employees();
        employee.setId(employeeId);
        employee.setEmail(email);

        when(userEmployeeRepository.findByUserId(userId)).thenReturn(Optional.of(ue));
        when(employeesRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        Optional<Employees> result = userEmployeeService.findOrAutoLinkEmployee(userId, email);
        assertTrue(result.isPresent());
        assertEquals(employeeId, result.get().getId());
        verify(userEmployeeRepository, never()).save(any());
    }

    @Test
    void findOrAutoLinkEmployee_NotLinked_AutoLinksByEmail() {
        Employees employee = new Employees();
        employee.setId(employeeId);
        employee.setEmail(email);

        when(userEmployeeRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(employeesRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(employee));
        when(userEmployeeRepository.existsByUserId(userId)).thenReturn(false);
        when(userEmployeeRepository.existsByEmployeeId(employeeId)).thenReturn(false);

        Optional<Employees> result = userEmployeeService.findOrAutoLinkEmployee(userId, email);
        assertTrue(result.isPresent());
        assertEquals(employeeId, result.get().getId());
        verify(userEmployeeRepository).save(any(UserEmployee.class));
    }

    @Test
    void findOrAutoLinkEmployee_EmployeeLinkedToAnotherUser_DoesNotStealOrReturn() {
        UUID otherUserId = UUID.randomUUID();
        Employees employee = new Employees();
        employee.setId(employeeId);
        employee.setEmail(email);

        when(userEmployeeRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(employeesRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(employee));
        when(userEmployeeRepository.existsByUserId(userId)).thenReturn(false);
        when(userEmployeeRepository.existsByEmployeeId(employeeId)).thenReturn(true); // already linked to other user

        Optional<Employees> result = userEmployeeService.findOrAutoLinkEmployee(userId, email);
        assertFalse(result.isPresent());
        verify(userEmployeeRepository, never()).save(any());
    }

    @Test
    void autoLinkEmployeeToUserByEmail_LinksWhenUserExists() {
        Users user = new Users();
        user.setId(userId);
        user.setEmail(email);

        when(userEmployeeRepository.existsByEmployeeId(employeeId)).thenReturn(false);
        when(usersRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(userEmployeeRepository.existsByUserId(userId)).thenReturn(false);

        userEmployeeService.autoLinkEmployeeToUserByEmail(employeeId, email);
        verify(userEmployeeRepository).save(any(UserEmployee.class));
    }
}
