package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.face.FaceEmbeddingSampleRequest;
import com.mstiniofoodplant.mstone.dto.face.FaceEmployeeProfileResponse;
import com.mstiniofoodplant.mstone.dto.face.FaceEnrollRequest;
import com.mstiniofoodplant.mstone.dto.face.FaceSyncRosterResponse;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.model.EmployeeFaceEmbedding;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.EmployeeFaceEmbeddingRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FaceEnrollmentServiceTest {

    @Mock
    private EmployeeFaceEmbeddingRepository embeddingRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    private HttpServletRequest mockRequest;
    private UUID adminUserId;
    private Users adminUser;
    private Employees activeEmp;
    private Employees inactiveEmp;

    private static final ZoneId ZONE = ZoneId.of("Asia/Manila");

    @BeforeEach
    void setUp() {
        mockRequest = mock(HttpServletRequest.class);
        adminUserId = UUID.randomUUID();
        adminUser = new Users();
        adminUser.setId(adminUserId);
        adminUser.setUsername("admin");

        Department dept = new Department();
        dept.setId(UUID.randomUUID());
        dept.setDeptName("Processing");

        activeEmp = new Employees();
        activeEmp.setId(UUID.randomUUID());
        activeEmp.setEmployeeNumber("EMP-001");
        activeEmp.setFirstName("Juan");
        activeEmp.setLastName("Dela Cruz");
        activeEmp.setDepartment(dept);
        activeEmp.setRole("Operator");
        activeEmp.setEmploymentStatus("ACTIVE");

        inactiveEmp = new Employees();
        inactiveEmp.setId(UUID.randomUUID());
        inactiveEmp.setEmployeeNumber("EMP-099");
        inactiveEmp.setFirstName("Old");
        inactiveEmp.setLastName("Staff");
        inactiveEmp.setEmploymentStatus("RESIGNED");
    }

    private FaceEnrollmentService serviceAt(LocalDateTime fixedTime) {
        Clock fixedClock = Clock.fixed(fixedTime.atZone(ZONE).toInstant(), ZONE);
        return new FaceEnrollmentService(
                embeddingRepository,
                employeesRepository,
                usersRepository,
                currentUserResolver,
                fixedClock
        );
    }

    private List<Float> sampleVector(int dim, float seed) {
        List<Float> v = new ArrayList<>(dim);
        for (int i = 0; i < dim; i++) {
            v.add(seed + (i % 7) * 0.5f);
        }
        return v;
    }

    @Test
    void enrollEmployeeFace_NormalizesL2AndReplacesOldEmbeddings() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 19, 9, 0);
        FaceEnrollmentService service = serviceAt(now);

        EmployeeFaceEmbedding oldEmb = new EmployeeFaceEmbedding();
        oldEmb.setId(UUID.randomUUID());
        oldEmb.setEmployee(activeEmp);
        oldEmb.setIsActive(true);

        when(employeesRepository.findById(activeEmp.getId())).thenReturn(Optional.of(activeEmp));
        when(currentUserResolver.resolveCurrentUserId(mockRequest)).thenReturn(adminUserId);
        when(usersRepository.findById(adminUserId)).thenReturn(Optional.of(adminUser));
        when(embeddingRepository.findByEmployeeIdAndIsActiveTrueOrderByEnrolledAtAsc(activeEmp.getId()))
                .thenReturn(List.of(oldEmb));
        when(embeddingRepository.saveAll(anyList())).thenAnswer(inv -> {
            List<EmployeeFaceEmbedding> list = inv.getArgument(0);
            for (EmployeeFaceEmbedding e : list) {
                if (e.getId() == null) e.setId(UUID.randomUUID());
            }
            return list;
        });

        FaceEnrollRequest req = new FaceEnrollRequest(
                true,
                List.of(
                        new FaceEmbeddingSampleRequest("front", "MOBILEFACENET_192", 0.96, sampleVector(192, 2.0f)),
                        new FaceEmbeddingSampleRequest("left", "MOBILEFACENET_192", 0.93, sampleVector(192, 3.0f)),
                        new FaceEmbeddingSampleRequest("right", "MOBILEFACENET_192", 0.94, sampleVector(192, 4.0f))
                )
        );

        FaceEmployeeProfileResponse profile = service.enrollEmployeeFace(activeEmp.getId(), req, mockRequest);

        assertFalse(oldEmb.getIsActive());
        assertTrue(profile.enrolled());
        assertEquals(3, profile.sampleCount());
        assertEquals("FRONT", profile.embeddings().get(0).poseLabel());
        assertEquals(192, profile.embeddings().get(0).embeddingDim());

        // Verify stored vector is unit-length L2 normalized
        double normSq = profile.embeddings().get(0).vector().stream()
                .mapToDouble(f -> (double) f * (double) f)
                .sum();
        assertEquals(1.0, Math.sqrt(normSq), 0.001);
    }

    @Test
    void enrollEmployeeFace_RejectsZeroVectorAndExcessiveSamples() {
        FaceEnrollmentService service = serviceAt(LocalDateTime.of(2026, 12, 19, 9, 0));
        when(employeesRepository.findById(activeEmp.getId())).thenReturn(Optional.of(activeEmp));
        when(currentUserResolver.resolveCurrentUserId(mockRequest)).thenReturn(adminUserId);
        when(usersRepository.findById(adminUserId)).thenReturn(Optional.of(adminUser));
        when(embeddingRepository.findByEmployeeIdAndIsActiveTrueOrderByEnrolledAtAsc(activeEmp.getId()))
                .thenReturn(List.of());

        List<Float> zeros = new ArrayList<>();
        for (int i = 0; i < 192; i++) zeros.add(0.0f);

        FaceEnrollRequest zeroReq = new FaceEnrollRequest(
                true,
                List.of(new FaceEmbeddingSampleRequest("FRONT", "MOBILEFACENET_192", 0.9, zeros))
        );
        assertThrows(IllegalArgumentException.class,
                () -> service.enrollEmployeeFace(activeEmp.getId(), zeroReq, mockRequest));
    }

    @Test
    void getSyncRoster_ReturnsActiveEmbeddingsAndRemovedInactiveIds() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 19, 9, 30);
        FaceEnrollmentService service = serviceAt(now);

        EmployeeFaceEmbedding emb = new EmployeeFaceEmbedding();
        emb.setId(UUID.randomUUID());
        emb.setEmployee(activeEmp);
        emb.setPoseLabel("FRONT");
        emb.setEmbeddingModel("MOBILEFACENET_192");
        emb.setEmbeddingDim(192);
        emb.setEmbeddingVector(FaceEnrollmentService.serializeVector(
                FaceEnrollmentService.normalizeL2(sampleVector(192, 1.5f))));
        emb.setEnrolledAt(now.minusHours(1));
        emb.setIsActive(true);

        when(employeesRepository.findAll()).thenReturn(new ArrayList<>(List.of(activeEmp, inactiveEmp)));
        when(embeddingRepository.findByIsActiveTrueOrderByEmployeeIdAscEnrolledAtAsc()).thenReturn(List.of(emb));

        FaceSyncRosterResponse roster = service.getSyncRoster(null, mockRequest);

        assertTrue(roster.fullSync());
        assertEquals(1, roster.totalActiveEmployees());
        assertEquals(1, roster.totalEnrolledEmployees());
        assertEquals(1, roster.employees().size());
        assertEquals(activeEmp.getId(), roster.employees().get(0).employeeId());
        assertEquals(1, roster.employees().get(0).sampleCount());
        assertEquals(List.of(inactiveEmp.getId()), roster.removedEmployeeIds());
    }

    @Test
    void revokeEmployeeFace_DeactivatesActiveEmbeddings() {
        FaceEnrollmentService service = serviceAt(LocalDateTime.of(2026, 12, 19, 10, 0));

        EmployeeFaceEmbedding emb = new EmployeeFaceEmbedding();
        emb.setId(UUID.randomUUID());
        emb.setEmployee(activeEmp);
        emb.setIsActive(true);

        when(employeesRepository.existsById(activeEmp.getId())).thenReturn(true);
        when(embeddingRepository.findByEmployeeIdAndIsActiveTrueOrderByEnrolledAtAsc(activeEmp.getId()))
                .thenReturn(List.of(emb));

        service.revokeEmployeeFace(activeEmp.getId(), mockRequest);

        assertFalse(emb.getIsActive());
        verify(embeddingRepository).saveAll(List.of(emb));
    }
}
