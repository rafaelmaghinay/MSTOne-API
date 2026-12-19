package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.face.FaceEmbeddingEntryResponse;
import com.mstiniofoodplant.mstone.dto.face.FaceEmbeddingSampleRequest;
import com.mstiniofoodplant.mstone.dto.face.FaceEmployeeProfileResponse;
import com.mstiniofoodplant.mstone.dto.face.FaceEnrollRequest;
import com.mstiniofoodplant.mstone.dto.face.FaceSyncRosterResponse;
import com.mstiniofoodplant.mstone.model.EmployeeFaceEmbedding;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.EmployeeFaceEmbeddingRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FaceEnrollmentService {

    public static final int MAX_SAMPLES_PER_ENROLLMENT = 5;
    public static final int MIN_EMBEDDING_DIM = 64;
    public static final int MAX_EMBEDDING_DIM = 512;
    public static final String DEFAULT_MODEL_NAME = "MOBILEFACENET_192";

    private static final Set<String> INACTIVE_EMPLOYMENT_STATUSES = Set.of(
            "INACTIVE", "RESIGNED", "TERMINATED", "SEPARATED", "ARCHIVED"
    );

    private final EmployeeFaceEmbeddingRepository embeddingRepository;
    private final EmployeesRepository employeesRepository;
    private final UsersRepository usersRepository;
    private final CurrentUserResolver currentUserResolver;
    private final Clock clock;

    @Autowired
    public FaceEnrollmentService(
            EmployeeFaceEmbeddingRepository embeddingRepository,
            EmployeesRepository employeesRepository,
            UsersRepository usersRepository,
            CurrentUserResolver currentUserResolver) {
        this(embeddingRepository, employeesRepository, usersRepository, currentUserResolver, Clock.systemDefaultZone());
    }

    FaceEnrollmentService(
            EmployeeFaceEmbeddingRepository embeddingRepository,
            EmployeesRepository employeesRepository,
            UsersRepository usersRepository,
            CurrentUserResolver currentUserResolver,
            Clock clock) {
        this.embeddingRepository = embeddingRepository;
        this.employeesRepository = employeesRepository;
        this.usersRepository = usersRepository;
        this.currentUserResolver = currentUserResolver;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public FaceSyncRosterResponse getSyncRoster(LocalDateTime since, HttpServletRequest httpRequest) {
        currentUserResolver.requireFaceSyncAccess(httpRequest, "Syncing employee face embeddings");

        LocalDateTime serverNow = LocalDateTime.now(clock);
        List<Employees> allEmployees = employeesRepository.findAll();
        allEmployees.sort(Comparator.comparing(
                e -> e.getEmployeeNumber() != null ? e.getEmployeeNumber() : "",
                String.CASE_INSENSITIVE_ORDER
        ));

        List<Employees> activeEmployees = new ArrayList<>();
        List<UUID> removedIds = new ArrayList<>();

        for (Employees emp : allEmployees) {
            if (isEmployeeActive(emp)) {
                activeEmployees.add(emp);
            } else {
                removedIds.add(emp.getId());
            }
        }

        boolean fullSync = (since == null);
        List<EmployeeFaceEmbedding> activeEmbeddings;
        List<Employees> employeesToEmit;

        if (fullSync) {
            activeEmbeddings = embeddingRepository.findByIsActiveTrueOrderByEmployeeIdAscEnrolledAtAsc();
            employeesToEmit = activeEmployees;
        } else {
            Set<UUID> touchedIds = new HashSet<>(embeddingRepository.findEmployeeIdsUpdatedSince(since));
            for (Employees emp : activeEmployees) {
                if (emp.getUpdatedAt() != null && !emp.getUpdatedAt().isBefore(since)) {
                    touchedIds.add(emp.getId());
                }
            }
            employeesToEmit = activeEmployees.stream()
                    .filter(emp -> touchedIds.contains(emp.getId()))
                    .collect(Collectors.toList());
            List<UUID> emitIds = employeesToEmit.stream().map(Employees::getId).collect(Collectors.toList());
            activeEmbeddings = emitIds.isEmpty()
                    ? Collections.emptyList()
                    : embeddingRepository.findActiveByEmployeeIds(emitIds);
        }

        Map<UUID, List<FaceEmbeddingEntryResponse>> byEmployee = new HashMap<>();
        for (EmployeeFaceEmbedding emb : activeEmbeddings) {
            if (emb.getEmployee() == null || emb.getEmployee().getId() == null) continue;
            byEmployee.computeIfAbsent(emb.getEmployee().getId(), k -> new ArrayList<>())
                    .add(toEmbeddingEntry(emb));
        }

        int totalEnrolled = 0;
        List<FaceEmployeeProfileResponse> profiles = new ArrayList<>(employeesToEmit.size());
        for (Employees emp : employeesToEmit) {
            List<FaceEmbeddingEntryResponse> entries = byEmployee.getOrDefault(emp.getId(), Collections.emptyList());
            if (!entries.isEmpty()) {
                totalEnrolled++;
            }
            LocalDateTime lastEnrolled = entries.stream()
                    .map(FaceEmbeddingEntryResponse::enrolledAt)
                    .filter(d -> d != null)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);

            profiles.add(new FaceEmployeeProfileResponse(
                    emp.getId(),
                    emp.getEmployeeNumber(),
                    formatEmployeeName(emp),
                    emp.getDepartment() != null ? emp.getDepartment().getDeptName() : null,
                    emp.getRole(),
                    emp.getEmploymentStatus(),
                    !entries.isEmpty(),
                    entries.size(),
                    lastEnrolled,
                    entries
            ));
        }

        if (!fullSync) {
            totalEnrolled = embeddingRepository.summarizeActiveEmbeddingsByEmployee().size();
        }

        return new FaceSyncRosterResponse(
                serverNow,
                fullSync,
                activeEmployees.size(),
                totalEnrolled,
                profiles,
                removedIds
        );
    }

    @Transactional(readOnly = true)
    public List<FaceEmployeeProfileResponse> listEmployeeFaceProfiles(
            String search,
            Boolean enrolledOnly,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireFaceProfileViewAccess(httpRequest, "Viewing employee face enrollment statuses");

        List<Employees> employees = employeesRepository.findAll();
        employees.sort(Comparator.comparing(
                e -> e.getEmployeeNumber() != null ? e.getEmployeeNumber() : "",
                String.CASE_INSENSITIVE_ORDER
        ));

        Map<UUID, SummaryTuple> summaryByEmp = new HashMap<>();
        for (Object[] row : embeddingRepository.summarizeActiveEmbeddingsByEmployee()) {
            UUID empId = (UUID) row[0];
            int count = row[1] != null ? ((Number) row[1]).intValue() : 0;
            LocalDateTime maxEnrolled = (LocalDateTime) row[2];
            summaryByEmp.put(empId, new SummaryTuple(count, maxEnrolled));
        }

        String lowerSearch = (search != null && !search.isBlank()) ? search.trim().toLowerCase(Locale.ROOT) : null;
        List<FaceEmployeeProfileResponse> result = new ArrayList<>();

        for (Employees emp : employees) {
            SummaryTuple summary = summaryByEmp.get(emp.getId());
            int sampleCount = summary != null ? summary.count : 0;
            boolean isEnrolled = sampleCount > 0;

            if (enrolledOnly != null && enrolledOnly != isEnrolled) {
                continue;
            }
            if (lowerSearch != null) {
                String empNum = emp.getEmployeeNumber() != null ? emp.getEmployeeNumber().toLowerCase(Locale.ROOT) : "";
                String fullName = formatEmployeeName(emp).toLowerCase(Locale.ROOT);
                String dept = emp.getDepartment() != null && emp.getDepartment().getDeptName() != null
                        ? emp.getDepartment().getDeptName().toLowerCase(Locale.ROOT) : "";
                if (!empNum.contains(lowerSearch) && !fullName.contains(lowerSearch) && !dept.contains(lowerSearch)) {
                    continue;
                }
            }

            result.add(new FaceEmployeeProfileResponse(
                    emp.getId(),
                    emp.getEmployeeNumber(),
                    formatEmployeeName(emp),
                    emp.getDepartment() != null ? emp.getDepartment().getDeptName() : null,
                    emp.getRole(),
                    emp.getEmploymentStatus(),
                    isEnrolled,
                    sampleCount,
                    summary != null ? summary.lastEnrolledAt : null,
                    Collections.emptyList()
            ));
        }

        return result;
    }

    @Transactional
    public FaceEmployeeProfileResponse enrollEmployeeFace(
            UUID employeeId,
            FaceEnrollRequest request,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireFaceEnrollmentAccess(httpRequest, "Enrolling employee face profile");

        if (request == null || request.samples() == null || request.samples().isEmpty()) {
            throw new IllegalArgumentException("At least one face embedding sample is required");
        }
        if (request.samples().size() > MAX_SAMPLES_PER_ENROLLMENT) {
            throw new IllegalArgumentException(
                    "Maximum of " + MAX_SAMPLES_PER_ENROLLMENT + " face samples allowed per enrollment");
        }

        Employees employee = employeesRepository.findById(employeeId)
                .orElseThrow(() -> new NoSuchElementException("Employee not found: " + employeeId));

        if (!isEmployeeActive(employee)) {
            throw new IllegalStateException("Cannot enroll face for inactive employee " + employee.getEmployeeNumber());
        }

        UUID userId = currentUserResolver.resolveCurrentUserId(httpRequest);
        Users enrolledBy = usersRepository.findById(userId).orElse(null);
        LocalDateTime now = LocalDateTime.now(clock);

        boolean replaceExisting = request.replaceExisting() == null || Boolean.TRUE.equals(request.replaceExisting());
        if (replaceExisting) {
            List<EmployeeFaceEmbedding> existing = embeddingRepository
                    .findByEmployeeIdAndIsActiveTrueOrderByEnrolledAtAsc(employeeId);
            if (!existing.isEmpty()) {
                for (EmployeeFaceEmbedding old : existing) {
                    old.setIsActive(false);
                    old.setUpdatedAt(now);
                }
                embeddingRepository.saveAll(existing);
            }
        }

        List<EmployeeFaceEmbedding> toSave = new ArrayList<>(request.samples().size());
        int expectedDim = -1;

        for (FaceEmbeddingSampleRequest sample : request.samples()) {
            if (sample == null || sample.vector() == null || sample.vector().isEmpty()) {
                throw new IllegalArgumentException("Each face sample must contain a non-empty embedding vector");
            }
            int dim = sample.vector().size();
            if (dim < MIN_EMBEDDING_DIM || dim > MAX_EMBEDDING_DIM) {
                throw new IllegalArgumentException(
                        "Unsupported embedding dimension: " + dim + " (expected " + MIN_EMBEDDING_DIM + ".." + MAX_EMBEDDING_DIM + ")");
            }
            if (expectedDim == -1) {
                expectedDim = dim;
            } else if (expectedDim != dim) {
                throw new IllegalArgumentException("All face samples in an enrollment must share the same vector dimension");
            }

            List<Float> normalized = normalizeL2(sample.vector());

            EmployeeFaceEmbedding entity = new EmployeeFaceEmbedding();
            entity.setEmployee(employee);
            entity.setPoseLabel(normalizePoseLabel(sample.poseLabel()));
            entity.setEmbeddingModel(normalizeModelName(sample.embeddingModel(), dim));
            entity.setEmbeddingDim(dim);
            entity.setEmbeddingVector(serializeVector(normalized));
            if (sample.qualityScore() != null && Double.isFinite(sample.qualityScore())) {
                double clamped = Math.max(0.0, Math.min(1.0, sample.qualityScore()));
                entity.setQualityScore(BigDecimal.valueOf(clamped).setScale(4, RoundingMode.HALF_UP));
            }
            entity.setEnrolledBy(enrolledBy);
            entity.setEnrolledAt(now);
            entity.setIsActive(true);
            entity.setCreatedAt(now);
            entity.setUpdatedAt(now);
            toSave.add(entity);
        }

        List<EmployeeFaceEmbedding> saved = embeddingRepository.saveAll(toSave);
        List<EmployeeFaceEmbedding> currentActive = replaceExisting
                ? saved
                : embeddingRepository.findByEmployeeIdAndIsActiveTrueOrderByEnrolledAtAsc(employeeId);

        List<FaceEmbeddingEntryResponse> entries = currentActive.stream()
                .map(this::toEmbeddingEntry)
                .collect(Collectors.toList());

        LocalDateTime lastEnrolled = entries.stream()
                .map(FaceEmbeddingEntryResponse::enrolledAt)
                .filter(d -> d != null)
                .max(LocalDateTime::compareTo)
                .orElse(now);

        return new FaceEmployeeProfileResponse(
                employee.getId(),
                employee.getEmployeeNumber(),
                formatEmployeeName(employee),
                employee.getDepartment() != null ? employee.getDepartment().getDeptName() : null,
                employee.getRole(),
                employee.getEmploymentStatus(),
                !entries.isEmpty(),
                entries.size(),
                lastEnrolled,
                entries
        );
    }

    @Transactional
    public void revokeEmployeeFace(UUID employeeId, HttpServletRequest httpRequest) {
        currentUserResolver.requireFaceRevokeAccess(httpRequest, "Revoking employee face profile");

        if (!employeesRepository.existsById(employeeId)) {
            throw new NoSuchElementException("Employee not found: " + employeeId);
        }

        List<EmployeeFaceEmbedding> active = embeddingRepository
                .findByEmployeeIdAndIsActiveTrueOrderByEnrolledAtAsc(employeeId);
        if (active.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        for (EmployeeFaceEmbedding emb : active) {
            emb.setIsActive(false);
            emb.setUpdatedAt(now);
        }
        embeddingRepository.saveAll(active);
    }

    // =========================================================================
    // HELPERS (Package-private / public for unit testing & GateService reuse)
    // =========================================================================

    public FaceEmbeddingEntryResponse toEmbeddingEntry(EmployeeFaceEmbedding emb) {
        return new FaceEmbeddingEntryResponse(
                emb.getId(),
                emb.getPoseLabel(),
                emb.getEmbeddingModel(),
                emb.getEmbeddingDim() != null ? emb.getEmbeddingDim() : 0,
                deserializeVector(emb.getEmbeddingVector()),
                emb.getQualityScore() != null ? emb.getQualityScore().doubleValue() : null,
                emb.getEnrolledAt()
        );
    }

    public static List<Float> normalizeL2(List<Float> raw) {
        double sumSq = 0.0;
        for (Float v : raw) {
            if (v == null || !Float.isFinite(v)) {
                throw new IllegalArgumentException("Embedding vector contains null or non-finite values");
            }
            sumSq += (double) v * (double) v;
        }
        double norm = Math.sqrt(sumSq);
        if (norm < 1e-6) {
            throw new IllegalArgumentException("Embedding vector norm is too close to zero");
        }
        List<Float> out = new ArrayList<>(raw.size());
        for (Float v : raw) {
            out.add((float) (v / norm));
        }
        return out;
    }

    public static String serializeVector(List<Float> vector) {
        StringBuilder sb = new StringBuilder(vector.size() * 11);
        for (int i = 0; i < vector.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(String.format(Locale.US, "%.6f", vector.get(i)));
        }
        return sb.toString();
    }

    public static List<Float> deserializeVector(String csv) {
        if (csv == null || csv.isBlank()) {
            return Collections.emptyList();
        }
        String[] parts = csv.split(",");
        List<Float> result = new ArrayList<>(parts.length);
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(Float.parseFloat(trimmed));
            }
        }
        return result;
    }

    private boolean isEmployeeActive(Employees emp) {
        if (emp == null) return false;
        String status = emp.getEmploymentStatus();
        if (status == null || status.isBlank()) return true;
        return !INACTIVE_EMPLOYMENT_STATUSES.contains(status.trim().toUpperCase(Locale.ROOT));
    }

    private String normalizePoseLabel(String pose) {
        if (pose == null || pose.isBlank()) return "FRONT";
        String cleaned = pose.trim().toUpperCase(Locale.ROOT);
        return cleaned.length() > 30 ? cleaned.substring(0, 30) : cleaned;
    }

    private String normalizeModelName(String model, int dim) {
        if (model == null || model.isBlank()) {
            return dim == 192 ? DEFAULT_MODEL_NAME : "MOBILEFACENET_" + dim;
        }
        String cleaned = model.trim().toUpperCase(Locale.ROOT);
        return cleaned.length() > 60 ? cleaned.substring(0, 60) : cleaned;
    }

    private String formatEmployeeName(Employees emp) {
        if (emp == null) return "";
        String first = emp.getFirstName() != null ? emp.getFirstName().trim() : "";
        String last = emp.getLastName() != null ? emp.getLastName().trim() : "";
        return (first + " " + last).trim();
    }

    private record SummaryTuple(int count, LocalDateTime lastEnrolledAt) {}
}
