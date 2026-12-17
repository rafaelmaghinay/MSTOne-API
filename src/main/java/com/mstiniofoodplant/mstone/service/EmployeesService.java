package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.EmployeeCreateRequest;
import com.mstiniofoodplant.mstone.dto.EmployeeResponse;
import com.mstiniofoodplant.mstone.dto.EmployeeUpdateRequest;
import com.mstiniofoodplant.mstone.dto.attendance.EmployeeQrResponse;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.repository.DepartmentRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class EmployeesService {
    private static final Pattern TRAILING_DIGITS_PATTERN = Pattern.compile("^(.*?)(\\d+)$");
    private static final String DEFAULT_EMPLOYEE_PREFIX = "EMP-";
    private static final int DEFAULT_DIGIT_WIDTH = 3;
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

    @Transactional(readOnly = true)
    public String getNextEmployeeNumber() {
        List<String> existingNumbers = employeesRepository.findAllEmployeeNumbers();
        String chosenPrefix = DEFAULT_EMPLOYEE_PREFIX;
        long maxNumber = 0;
        int digitWidth = DEFAULT_DIGIT_WIDTH;

        if (existingNumbers != null && !existingNumbers.isEmpty()) {
            Map<String, long[]> prefixStats = new HashMap<>(); // [count, maxNum, maxWidth]
            for (String raw : existingNumbers) {
                if (raw == null) {
                    continue;
                }
                String trimmed = raw.trim();
                Matcher matcher = TRAILING_DIGITS_PATTERN.matcher(trimmed);
                if (!matcher.matches()) {
                    continue;
                }
                String prefix = matcher.group(1);
                String digits = matcher.group(2);
                long num;
                try {
                    num = Long.parseLong(digits);
                } catch (NumberFormatException ignored) {
                    continue;
                }
                long[] stats = prefixStats.computeIfAbsent(prefix, k -> new long[] { 0L, 0L, 0L });
                stats[0] += 1;
                if (num > stats[1]) {
                    stats[1] = num;
                }
                if (digits.length() > stats[2]) {
                    stats[2] = digits.length();
                }
            }

            if (!prefixStats.isEmpty()) {
                String bestPrefix = null;
                long[] bestStats = null;
                for (Map.Entry<String, long[]> entry : prefixStats.entrySet()) {
                    String prefix = entry.getKey();
                    long[] stats = entry.getValue();
                    if (bestStats == null
                            || stats[0] > bestStats[0]
                            || (stats[0] == bestStats[0] && stats[1] > bestStats[1])
                            || (stats[0] == bestStats[0] && stats[1] == bestStats[1]
                                    && DEFAULT_EMPLOYEE_PREFIX.equalsIgnoreCase(prefix))) {
                        bestPrefix = prefix;
                        bestStats = stats;
                    }
                }
                if (bestPrefix != null && bestStats != null) {
                    chosenPrefix = bestPrefix;
                    maxNumber = bestStats[1];
                    digitWidth = (int) Math.max(bestStats[2], bestPrefix.isEmpty() ? 1 : DEFAULT_DIGIT_WIDTH);
                }
            }
        }

        long next = maxNumber + 1;
        String candidate = formatEmployeeNumber(chosenPrefix, next, digitWidth);
        while (employeesRepository.existsByEmployeeNumberIgnoreCase(candidate)) {
            next++;
            candidate = formatEmployeeNumber(chosenPrefix, next, digitWidth);
        }
        return candidate;
    }

    private String formatEmployeeNumber(String prefix, long number, int width) {
        String numStr = width > 1 ? String.format("%0" + width + "d", number) : Long.toString(number);
        return prefix + numStr;
    }

    @Transactional
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        Employees employee = new Employees();
        LocalDateTime now = LocalDateTime.now();
        String requestedNumber = request.getEmployeeNumber() != null ? request.getEmployeeNumber().trim() : "";
        String employeeNumber;
        if (requestedNumber.isEmpty()) {
            employeeNumber = getNextEmployeeNumber();
        } else {
            if (employeesRepository.existsByEmployeeNumberIgnoreCase(requestedNumber)) {
                throw new IllegalArgumentException("Employee number already exists: " + requestedNumber);
            }
            employeeNumber = requestedNumber;
        }
        employee.setEmployeeNumber(employeeNumber);
        employee.setFirstName(request.getFirstName().trim());
        employee.setMiddleName(request.getMiddleName() == null ? "" : request.getMiddleName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setGender(request.getGender());
        employee.setEmail(normalizeOptionalEmail(request.getEmail()));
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
        employee.setQrToken(generateQrToken());
        employee.setGateQrToken(generateGateQrToken());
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
        if (request.getGender() != null) {
            employee.setGender(request.getGender());
        }
        employee.setEmail(normalizeOptionalEmail(request.getEmail()));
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

    @Transactional
    public EmployeeQrResponse getEmployeeQr(UUID id) {
        Employees employee = employeesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        if (employee.getQrToken() == null || employee.getQrToken().trim().isEmpty()) {
            employee.setQrToken(generateQrToken());
            employee.setUpdatedAt(LocalDateTime.now());
            employee = employeesRepository.save(employee);
        }
        return toQrResponse(employee);
    }

    @Transactional
    public EmployeeQrResponse regenerateEmployeeQr(UUID id) {
        Employees employee = employeesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        employee.setQrToken(generateQrToken());
        employee.setUpdatedAt(LocalDateTime.now());
        employee = employeesRepository.save(employee);
        return toQrResponse(employee, employee.getQrToken());
    }

    @Transactional
    public EmployeeQrResponse getEmployeeGateQr(UUID id) {
        Employees employee = employeesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        if (employee.getGateQrToken() == null || employee.getGateQrToken().trim().isEmpty()) {
            employee.setGateQrToken(generateGateQrToken());
            employee.setUpdatedAt(LocalDateTime.now());
            employee = employeesRepository.save(employee);
        }
        return toQrResponse(employee, employee.getGateQrToken());
    }

    @Transactional
    public EmployeeQrResponse regenerateEmployeeGateQr(UUID id) {
        Employees employee = employeesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        employee.setGateQrToken(generateGateQrToken());
        employee.setUpdatedAt(LocalDateTime.now());
        employee = employeesRepository.save(employee);
        return toQrResponse(employee, employee.getGateQrToken());
    }

    private EmployeeQrResponse toQrResponse(Employees employee, String token) {
        String fullName = ((employee.getFirstName() != null ? employee.getFirstName() : "")
                + " "
                + (employee.getLastName() != null ? employee.getLastName() : "")).trim();
        return new EmployeeQrResponse(
                employee.getId(),
                employee.getEmployeeNumber(),
                fullName,
                employee.getDeptName(),
                employee.getRole(),
                employee.getEmploymentStatus(),
                token);
    }

    private EmployeeQrResponse toQrResponse(Employees employee) {
        return toQrResponse(employee, employee.getQrToken());
    }

    private String generateQrToken() {
        return "MSTONE-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }

    private String generateGateQrToken() {
        return "GATE-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }

    private EmployeeResponse toResponse(Employees employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeNumber(),
                employee.getFirstName(),
                employee.getMiddleName(),
                employee.getLastName(),
                employee.getGender(),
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

    private String normalizeOptionalEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Department resolveDepartment(UUID departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));
    }
}
