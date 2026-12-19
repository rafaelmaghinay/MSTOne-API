package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductOcrExtractResponse;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductOrderContextResponse;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductReportRequest;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductReportResponse;
import com.mstiniofoodplant.mstone.service.byproduct.ByProductOcrService;
import com.mstiniofoodplant.mstone.service.byproduct.ByProductRecoveryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/production/by-products")
public class ByProductRecoveryController {

    private final ByProductRecoveryService recoveryService;
    private final ByProductOcrService ocrService;

    public ByProductRecoveryController(
            ByProductRecoveryService recoveryService,
            ByProductOcrService ocrService) {
        this.recoveryService = recoveryService;
        this.ocrService = ocrService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getReports(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest httpRequest) {
        try {
            List<ByProductReportResponse> reports = recoveryService.getReports(orderId, startDate, endDate, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "By-product recovery reports retrieved successfully.", reports));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getReportById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            ByProductReportResponse report = recoveryService.getReportById(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "By-product recovery report retrieved successfully.", report));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse> getOrderContext(
            @PathVariable UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            ByProductOrderContextResponse ctx = recoveryService.getOrderContext(orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order by-product context retrieved.", ctx));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createReport(
            @Valid @RequestBody ByProductReportRequest request,
            HttpServletRequest httpRequest) {
        try {
            ByProductReportResponse saved = recoveryService.createReport(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "By-product recovery yield report recorded successfully.", saved));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateReport(
            @PathVariable UUID id,
            @Valid @RequestBody ByProductReportRequest request,
            HttpServletRequest httpRequest) {
        try {
            ByProductReportResponse saved = recoveryService.updateReport(id, request, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "By-product recovery yield report updated successfully.", saved));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteReport(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            recoveryService.deleteReport(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "By-product recovery yield report deleted.", null));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping(value = "/ocr/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> extractOcr(
            @RequestPart(value = "tallySheet", required = false) MultipartFile tallySheet,
            @RequestPart(value = "reportPhoto", required = false) MultipartFile reportPhoto,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) BigDecimal totalNetLiveWeightKg,
            HttpServletRequest httpRequest) {
        try {
            ByProductOcrExtractResponse extracted = ocrService.extractFromForms(
                    tallySheet, reportPhoto, orderId, totalNetLiveWeightKg, httpRequest
            );
            return ResponseEntity.ok(new ApiResponse(true, "By-product tally & recovery sheet extracted successfully.", extracted));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ApiResponse(false, ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to extract by-product report: " + ex.getMessage()));
        }
    }
}
