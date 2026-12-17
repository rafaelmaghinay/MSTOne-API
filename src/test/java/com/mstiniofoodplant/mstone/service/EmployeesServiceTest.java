package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.EmployeeCreateRequest;
import com.mstiniofoodplant.mstone.dto.EmployeeResponse;
import com.mstiniofoodplant.mstone.dto.EmployeeUpdateRequest;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.repository.DepartmentRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeesServiceTest {

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private UserEmployeeService userEmployeeService;

    @InjectMocks
    private EmployeesService employeesService;

    private UUID employeeId;

    @BeforeEach
    void setUp() {
        employeeId = UUID.randomUUID();
    }

    @Test
    void createEmployee_IncludesStatutoryNumbers() {
        EmployeeCreateRequest request = new EmployeeCreateRequest();
        request.setEmployeeNumber("EMP-1001");
        request.setFirstName("Juan");
        request.setLastName("Dela Cruz");
        request.setMiddleName("Santos");
        request.setEmail("juan.delacruz@mstone.local");
        request.setRole("Production Staff");
        request.setHireDate(LocalDate.of(2026, 1, 15));
        request.setEmploymentStatus("ACTIVE");
        request.setEmploymentClassification("REGULAR");
        request.setContactNumber("09171234567");
        request.setSsNumber("34-1234567-8");
        request.setTin("123-456-789-000");
        request.setPhilhealthNumber("12-345678901-2");

        when(employeesRepository.save(any(Employees.class))).thenAnswer(invocation -> {
            Employees emp = invocation.getArgument(0);
            emp.setId(employeeId);
            return emp;
        });

        EmployeeResponse response = employeesService.createEmployee(request);

        assertNotNull(response);
        assertEquals("34-1234567-8", response.getSsNumber());
        assertEquals("34-1234567-8", response.getSsNumberSnakeCase());
        assertEquals("34-1234567-8", response.getSssNumberSnakeCase());
        assertEquals("123-456-789-000", response.getTin());
        assertEquals("123-456-789-000", response.getTinNumberSnakeCase());
        assertEquals("12-345678901-2", response.getPhilhealthNumber());
        assertEquals("12-345678901-2", response.getPhilhealthNumberSnakeCase());
    }

    @Test
    void updateEmployee_UpdatesStatutoryNumbers() {
        Employees existing = new Employees();
        existing.setId(employeeId);
        existing.setEmployeeNumber("EMP-1001");
        existing.setFirstName("Juan");
        existing.setLastName("Dela Cruz");
        existing.setEmail("juan.delacruz@mstone.local");
        existing.setRole("Production Staff");
        existing.setSsNumber("00-0000000-0");
        existing.setTin("000-000-000-000");
        existing.setPhilhealthNumber("00-000000000-0");

        when(employeesRepository.findById(employeeId)).thenReturn(Optional.of(existing));
        when(employeesRepository.save(any(Employees.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeUpdateRequest updateRequest = new EmployeeUpdateRequest();
        updateRequest.setEmployeeNumber("EMP-1001");
        updateRequest.setFirstName("Juan");
        updateRequest.setLastName("Dela Cruz");
        updateRequest.setEmail("juan.delacruz@mstone.local");
        updateRequest.setRole("Production Staff");
        updateRequest.setSsNumber("34-9876543-2");
        updateRequest.setTin("987-654-321-000");
        updateRequest.setPhilhealthNumber("98-765432109-8");

        EmployeeResponse response = employeesService.updateEmployee(employeeId, updateRequest);

        assertEquals("34-9876543-2", response.getSsNumber());
        assertEquals("987-654-321-000", response.getTin());
        assertEquals("98-765432109-8", response.getPhilhealthNumber());
        verify(employeesRepository).save(existing);
    }

    @Test
    void getEmployee_ReturnsStatutoryNumbers() {
        Employees existing = new Employees();
        existing.setId(employeeId);
        existing.setEmployeeNumber("EMP-1001");
        existing.setFirstName("Maria");
        existing.setLastName("Clara");
        existing.setEmail("maria.clara@mstone.local");
        existing.setRole("Quality Analyst");
        existing.setSsNumber("11-2223334-5");
        existing.setTin("444-555-666-000");
        existing.setPhilhealthNumber("77-888999000-1");

        when(employeesRepository.findById(employeeId)).thenReturn(Optional.of(existing));

        EmployeeResponse response = employeesService.getEmployee(employeeId);

        assertEquals("11-2223334-5", response.getSsNumber());
        assertEquals("444-555-666-000", response.getTin());
        assertEquals("77-888999000-1", response.getPhilhealthNumber());
    }

    @Test
    void deleteEmployee_ExistingEmployee_UnlinksAndDeletes() {
        Employees existing = new Employees();
        existing.setId(employeeId);

        when(employeesRepository.findById(employeeId)).thenReturn(Optional.of(existing));

        employeesService.deleteEmployee(employeeId);

        verify(userEmployeeService).unlinkEmployee(employeeId);
        verify(employeesRepository).delete(existing);
    }

    @Test
    void deleteEmployee_NotFound_ThrowsIllegalArgumentException() {
        when(employeesRepository.findById(employeeId)).thenReturn(Optional.empty());

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> employeesService.deleteEmployee(employeeId));
    }

    @Test
    void getNextEmployeeNumber_EmptyTable_DefaultsToEmp001() {
        when(employeesRepository.findAllEmployeeNumbers()).thenReturn(java.util.List.of());
        when(employeesRepository.existsByEmployeeNumberIgnoreCase("EMP-001")).thenReturn(false);

        assertEquals("EMP-001", employeesService.getNextEmployeeNumber());
    }

    @Test
    void getNextEmployeeNumber_ExistingEmpPrefix_IncrementsHighest() {
        when(employeesRepository.findAllEmployeeNumbers())
                .thenReturn(java.util.List.of("EMP-001", "EMP-002", "EMP-009"));
        when(employeesRepository.existsByEmployeeNumberIgnoreCase("EMP-010")).thenReturn(false);

        assertEquals("EMP-010", employeesService.getNextEmployeeNumber());
    }

    @Test
    void createEmployee_BlankEmployeeNumber_AutoGeneratesNextNumber() {
        EmployeeCreateRequest request = new EmployeeCreateRequest();
        request.setEmployeeNumber("   ");
        request.setFirstName("Ana");
        request.setLastName("Reyes");
        request.setEmail("ana.reyes@mstone.local");
        request.setRole("Employee");

        when(employeesRepository.findAllEmployeeNumbers())
                .thenReturn(java.util.List.of("EMP-001", "EMP-002"));
        when(employeesRepository.existsByEmployeeNumberIgnoreCase("EMP-003")).thenReturn(false);
        when(employeesRepository.save(any(Employees.class))).thenAnswer(invocation -> {
            Employees emp = invocation.getArgument(0);
            emp.setId(employeeId);
            return emp;
        });

        EmployeeResponse response = employeesService.createEmployee(request);

        assertEquals("EMP-003", response.getEmployeeNumber());
    }

    @Test
    void createEmployee_NullOrBlankEmail_SavesAsNullAndSkipsAutoLink() {
        EmployeeCreateRequest nullEmailReq = new EmployeeCreateRequest();
        nullEmailReq.setEmployeeNumber("EMP-2001");
        nullEmailReq.setFirstName("Pedro");
        nullEmailReq.setLastName("Penduko");
        nullEmailReq.setEmail(null);
        nullEmailReq.setRole("Line Worker");

        when(employeesRepository.save(any(Employees.class))).thenAnswer(invocation -> {
            Employees emp = invocation.getArgument(0);
            emp.setId(employeeId);
            return emp;
        });

        EmployeeResponse resp1 = employeesService.createEmployee(nullEmailReq);
        assertNull(resp1.getEmail());

        EmployeeCreateRequest blankEmailReq = new EmployeeCreateRequest();
        blankEmailReq.setEmployeeNumber("EMP-2002");
        blankEmailReq.setFirstName("Jose");
        blankEmailReq.setLastName("Rizal");
        blankEmailReq.setEmail("   ");
        blankEmailReq.setRole("Line Worker");

        EmployeeResponse resp2 = employeesService.createEmployee(blankEmailReq);
        assertNull(resp2.getEmail());

        verifyNoInteractions(userEmployeeService);
    }

    @Test
    void updateEmployee_NullOrBlankEmail_ClearsEmailToNull() {
        Employees existing = new Employees();
        existing.setId(employeeId);
        existing.setEmployeeNumber("EMP-2001");
        existing.setFirstName("Pedro");
        existing.setLastName("Penduko");
        existing.setEmail("pedro@mstone.local");
        existing.setRole("Line Worker");

        when(employeesRepository.findById(employeeId)).thenReturn(Optional.of(existing));
        when(employeesRepository.save(any(Employees.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeUpdateRequest updateReq = new EmployeeUpdateRequest();
        updateReq.setEmployeeNumber("EMP-2001");
        updateReq.setFirstName("Pedro");
        updateReq.setLastName("Penduko");
        updateReq.setEmail("");
        updateReq.setRole("Line Worker");

        EmployeeResponse response = employeesService.updateEmployee(employeeId, updateReq);
        assertNull(response.getEmail());
        assertNull(existing.getEmail());
    }

    @Test
    void employeeRequestValidation_OptionalEmailAcceptsNullAndEmptyButRejectsMalformed() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        EmployeeCreateRequest createReq = new EmployeeCreateRequest();
        createReq.setFirstName("Pedro");
        createReq.setLastName("Penduko");
        createReq.setRole("Line Worker");
        createReq.setEmail(null);
        assertTrue(validator.validate(createReq).isEmpty());

        createReq.setEmail("");
        assertTrue(validator.validate(createReq).isEmpty());

        createReq.setEmail("not-an-email");
        assertFalse(validator.validate(createReq).isEmpty());

        EmployeeUpdateRequest updateReq = new EmployeeUpdateRequest();
        updateReq.setEmployeeNumber("EMP-2001");
        updateReq.setFirstName("Pedro");
        updateReq.setLastName("Penduko");
        updateReq.setRole("Line Worker");
        updateReq.setEmail(null);
        assertTrue(validator.validate(updateReq).isEmpty());

        updateReq.setEmail("");
        assertTrue(validator.validate(updateReq).isEmpty());

        updateReq.setEmail("not-an-email");
        assertFalse(validator.validate(updateReq).isEmpty());
    }

    @Test
    void createAndUpdateEmployee_HandlesGenderAndParsing() {
        EmployeeCreateRequest createReq = new EmployeeCreateRequest();
        createReq.setEmployeeNumber("EMP-3001");
        createReq.setFirstName("Carlos");
        createReq.setLastName("Mendoza");
        createReq.setGender(com.mstiniofoodplant.mstone.enums.Gender.MALE);
        createReq.setRole("Line Worker");

        when(employeesRepository.save(any(Employees.class))).thenAnswer(invocation -> {
            Employees emp = invocation.getArgument(0);
            emp.setId(employeeId);
            return emp;
        });

        EmployeeResponse created = employeesService.createEmployee(createReq);
        assertEquals(com.mstiniofoodplant.mstone.enums.Gender.MALE, created.getGender());

        Employees existing = new Employees();
        existing.setId(employeeId);
        existing.setEmployeeNumber("EMP-3001");
        existing.setFirstName("Carlos");
        existing.setLastName("Mendoza");
        existing.setGender(com.mstiniofoodplant.mstone.enums.Gender.MALE);
        existing.setRole("Line Worker");

        when(employeesRepository.findById(employeeId)).thenReturn(Optional.of(existing));

        EmployeeUpdateRequest updateReq = new EmployeeUpdateRequest();
        updateReq.setEmployeeNumber("EMP-3001");
        updateReq.setFirstName("Carla");
        updateReq.setLastName("Mendoza");
        updateReq.setGender(com.mstiniofoodplant.mstone.enums.Gender.FEMALE);
        updateReq.setRole("Line Worker");

        EmployeeResponse updated = employeesService.updateEmployee(employeeId, updateReq);
        assertEquals(com.mstiniofoodplant.mstone.enums.Gender.FEMALE, updated.getGender());

        assertEquals(com.mstiniofoodplant.mstone.enums.Gender.MALE, com.mstiniofoodplant.mstone.enums.Gender.fromValue("male"));
        assertEquals(com.mstiniofoodplant.mstone.enums.Gender.MALE, com.mstiniofoodplant.mstone.enums.Gender.fromValue("M"));
        assertEquals(com.mstiniofoodplant.mstone.enums.Gender.FEMALE, com.mstiniofoodplant.mstone.enums.Gender.fromValue("Female"));
        assertEquals(com.mstiniofoodplant.mstone.enums.Gender.FEMALE, com.mstiniofoodplant.mstone.enums.Gender.fromValue("f"));
        assertNull(com.mstiniofoodplant.mstone.enums.Gender.fromValue("  "));
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> com.mstiniofoodplant.mstone.enums.Gender.fromValue("UNKNOWN"));
    }

    @Test
    void getAndRegenerateEmployeeQr_GeneratesAndRotatesQrToken() {
        Employees existing = new Employees();
        existing.setId(employeeId);
        existing.setEmployeeNumber("EMP-4001");
        existing.setFirstName("Elena");
        existing.setLastName("Gomez");
        existing.setRole("Line Worker");
        existing.setQrToken(null);

        when(employeesRepository.findById(employeeId)).thenReturn(Optional.of(existing));
        when(employeesRepository.save(any(Employees.class))).thenAnswer(inv -> inv.getArgument(0));

        var firstQr = employeesService.getEmployeeQr(employeeId);
        assertNotNull(firstQr.getQrToken());
        assertFalse(firstQr.getQrToken().isBlank());
        assertEquals("EMP-4001", firstQr.getEmployeeNumber());

        String oldToken = firstQr.getQrToken();
        var rotatedQr = employeesService.regenerateEmployeeQr(employeeId);
        assertNotNull(rotatedQr.getQrToken());
        assertFalse(oldToken.equals(rotatedQr.getQrToken()));
    }

    @Test
    void getAndRegenerateEmployeeGateQr_IsIsolatedFromPlantGmpQrToken() {
        Employees existing = new Employees();
        existing.setId(employeeId);
        existing.setEmployeeNumber("EMP-4002");
        existing.setFirstName("Carlos");
        existing.setLastName("Reyes");
        existing.setRole("Line Worker");
        existing.setQrToken("MSTONE-PLANTTOKEN");
        existing.setGateQrToken(null);

        when(employeesRepository.findById(employeeId)).thenReturn(Optional.of(existing));
        when(employeesRepository.save(any(Employees.class))).thenAnswer(inv -> inv.getArgument(0));

        var firstGateQr = employeesService.getEmployeeGateQr(employeeId);
        assertNotNull(firstGateQr.getQrToken());
        assertTrue(firstGateQr.getQrToken().startsWith("GATE-"));
        assertEquals("MSTONE-PLANTTOKEN", existing.getQrToken());

        String oldGate = firstGateQr.getQrToken();
        var rotatedGateQr = employeesService.regenerateEmployeeGateQr(employeeId);
        assertTrue(rotatedGateQr.getQrToken().startsWith("GATE-"));
        assertFalse(oldGate.equals(rotatedGateQr.getQrToken()));
        assertEquals("MSTONE-PLANTTOKEN", existing.getQrToken());
    }
}
