package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptResponse;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceivingSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingOcrExtractResponse;
import com.mstiniofoodplant.mstone.service.LiveChickenReceivingService;
import com.mstiniofoodplant.mstone.service.ocr.ReceivingOcrService;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/production/receiving")
public class LiveChickenReceivingController {

    private final LiveChickenReceivingService receivingService;
    private final ReceivingOcrService receivingOcrService;

    public LiveChickenReceivingController(
            LiveChickenReceivingService receivingService,
            ReceivingOcrService receivingOcrService) {
        this.receivingService = receivingService;
        this.receivingOcrService = receivingOcrService;
    }

    /**
     * POST /api/production/receiving/ocr/extract - Extract handwritten data & compute tally math from
     * Withdrawal Authority Form and/or Birds Tally Sheet photos.
     */
    @PostMapping(value = "/ocr/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> extractFromPaperForms(
            @RequestPart(value = "withdrawalForm", required = false) MultipartFile withdrawalForm,
            @RequestPart(value = "tallySheet", required = false) MultipartFile tallySheet,
            @RequestParam(value = "productionDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate productionDate,
            HttpServletRequest httpRequest) {
        try {
            ReceivingOcrExtractResponse extracted = receivingOcrService.extractFromForms(
                    withdrawalForm, tallySheet, productionDate, httpRequest
            );
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Receiving paper forms extracted and calculated successfully",
                    extracted
            ));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to run handwriting OCR: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/receiving - Record a new live chicken truck delivery
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createReceipt(
            @Valid @RequestBody LiveChickenReceiptCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            LiveChickenReceiptResponse created = receivingService.createReceipt(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Live chicken receiving record created successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to create receiving record: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/receiving - List receiving records with optional filters
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getReceipts(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest httpRequest) {
        try {
            List<LiveChickenReceiptResponse> receipts = receivingService.getReceipts(
                    orderId, supplierName, plateNumber, startDate, endDate, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Live chicken receiving records retrieved successfully", receipts));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve receiving records: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/receiving/{id} - Get receiving record by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getReceiptById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            LiveChickenReceiptResponse receipt = receivingService.getReceiptById(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Live chicken receiving record retrieved successfully", receipt));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve receiving record: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/production/receiving/{id} - Update a truck receiving record
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateReceipt(
            @PathVariable UUID id,
            @Valid @RequestBody LiveChickenReceiptUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            LiveChickenReceiptResponse updated = receivingService.updateReceipt(id, request, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Live chicken receiving record updated successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to update receiving record: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/production/receiving/{id} - Delete a receiving record
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteReceipt(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            receivingService.deleteReceipt(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Live chicken receiving record deleted successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to delete receiving record: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/receiving/order/{orderId}/summary - Aggregated receiving totals per daily production order
     */
    @GetMapping("/order/{orderId}/summary")
    public ResponseEntity<ApiResponse> getReceivingSummary(
            @PathVariable UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            LiveChickenReceivingSummaryResponse summary = receivingService.getReceivingSummaryByOrderId(orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Receiving summary retrieved successfully", summary));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve receiving summary: " + e.getMessage()));
        }
    }
}
