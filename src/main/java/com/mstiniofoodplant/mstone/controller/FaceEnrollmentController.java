package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.face.FaceEnrollRequest;
import com.mstiniofoodplant.mstone.service.FaceEnrollmentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/face")
public class FaceEnrollmentController {

    private final FaceEnrollmentService faceEnrollmentService;

    public FaceEnrollmentController(FaceEnrollmentService faceEnrollmentService) {
        this.faceEnrollmentService = faceEnrollmentService;
    }

    @GetMapping("/embeddings")
    public ResponseEntity<ApiResponse> getSyncRoster(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Employee face embeddings retrieved successfully",
                    faceEnrollmentService.getSyncRoster(since, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/employees")
    public ResponseEntity<ApiResponse> listEmployeeFaceProfiles(
            HttpServletRequest request,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean enrolledOnly) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Employee face enrollment statuses retrieved successfully",
                    faceEnrollmentService.listEmployeeFaceProfiles(search, enrolledOnly, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping("/employees/{employeeId}/enroll")
    public ResponseEntity<ApiResponse> enrollEmployeeFace(
            HttpServletRequest request,
            @PathVariable UUID employeeId,
            @Valid @RequestBody FaceEnrollRequest enrollRequest) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Employee face profile enrolled successfully",
                    faceEnrollmentService.enrollEmployeeFace(employeeId, enrollRequest, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @DeleteMapping("/employees/{employeeId}")
    public ResponseEntity<ApiResponse> revokeEmployeeFace(
            HttpServletRequest request,
            @PathVariable UUID employeeId) {
        try {
            faceEnrollmentService.revokeEmployeeFace(employeeId, request);
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Employee face profile revoked successfully"));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }
}
