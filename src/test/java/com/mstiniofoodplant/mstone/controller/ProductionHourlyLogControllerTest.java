package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogResponse;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.OrderHourlyMonitoringResponse;
import com.mstiniofoodplant.mstone.dto.production.report.HourlyProductionReportResponse;
import com.mstiniofoodplant.mstone.service.ProductionHourlyLogService;
import com.mstiniofoodplant.mstone.service.ProductionReportExcelService;
import com.mstiniofoodplant.mstone.service.ProductionReportService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionHourlyLogControllerTest {

    @Mock
    private ProductionHourlyLogService hourlyLogService;

    @Mock
    private ProductionReportService reportService;

    @Mock
    private ProductionReportExcelService excelService;

    @Test
    @DisplayName("All hourly monitoring endpoints return 503 Service Unavailable by default while under work")
    void hourlyLogController_disabledByDefault_returns503ForAllEndpoints() {
        ProductionHourlyLogController controller = new ProductionHourlyLogController(hourlyLogService);
        HttpServletRequest req = mock(HttpServletRequest.class);
        UUID id = UUID.randomUUID();

        ResponseEntity<ApiResponse> r1 = controller.createLog(new HourlyLogCreateRequest(), req);
        ResponseEntity<ApiResponse> r2 = controller.getLogs(id, null, null, null, req);
        ResponseEntity<ApiResponse> r3 = controller.getLogById(id, req);
        ResponseEntity<ApiResponse> r4 = controller.updateLog(id, new HourlyLogUpdateRequest(), req);
        ResponseEntity<ApiResponse> r5 = controller.deleteLog(id, req);
        ResponseEntity<ApiResponse> r6 = controller.getOrderHourlyMonitoring(id, req);
        ResponseEntity<ApiResponse> r7 = controller.generateStandardSlots(id, LocalTime.of(7, 0), 8, 4, req);

        for (ResponseEntity<ApiResponse> resp : List.of(r1, r2, r3, r4, r5, r6, r7)) {
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE, resp.getStatusCode());
            assertNotNull(resp.getBody());
            assertFalse(resp.getBody().isSuccess());
            assertEquals(ProductionHourlyLogController.HOURLY_MONITORING_DISABLED_MESSAGE, resp.getBody().getMessage());
        }

        verifyNoInteractions(hourlyLogService);
    }

    @Test
    @DisplayName("Hourly monitoring endpoints delegate normally when feature flag is enabled")
    void hourlyLogController_enabled_delegatesNormally() {
        ProductionHourlyLogController controller = new ProductionHourlyLogController(hourlyLogService);
        controller.setHourlyMonitoringEnabled(true);
        HttpServletRequest req = mock(HttpServletRequest.class);
        UUID orderId = UUID.randomUUID();

        HourlyLogResponse logResp = new HourlyLogResponse();
        when(hourlyLogService.getLogs(orderId, null, null, null, req)).thenReturn(Collections.singletonList(logResp));
        when(hourlyLogService.getOrderHourlyMonitoring(orderId, req)).thenReturn(new OrderHourlyMonitoringResponse());

        ResponseEntity<ApiResponse> logsResp = controller.getLogs(orderId, null, null, null, req);
        ResponseEntity<ApiResponse> monitoringResp = controller.getOrderHourlyMonitoring(orderId, req);

        assertEquals(HttpStatus.OK, logsResp.getStatusCode());
        assertTrue(logsResp.getBody().isSuccess());
        assertEquals(HttpStatus.OK, monitoringResp.getStatusCode());
        assertTrue(monitoringResp.getBody().isSuccess());

        verify(hourlyLogService, times(1)).getLogs(orderId, null, null, null, req);
        verify(hourlyLogService, times(1)).getOrderHourlyMonitoring(orderId, req);
    }

    @Test
    @DisplayName("Report controller omits hourly-production type and returns 503 for hourly report endpoints when disabled")
    void reportController_hourlyDisabled_omitsTypeAndReturns503() {
        ProductionReportController controller = new ProductionReportController(reportService, excelService);
        HttpServletRequest req = mock(HttpServletRequest.class);

        ResponseEntity<ApiResponse> typesResp = controller.getReportTypes();
        assertEquals(HttpStatus.OK, typesResp.getStatusCode());
        @SuppressWarnings("unchecked")
        List<Map<String, String>> types = (List<Map<String, String>>) typesResp.getBody().getData();
        assertFalse(types.stream().anyMatch(t -> "hourly-production".equals(t.get("slug"))));

        ResponseEntity<ApiResponse> jsonResp = controller.getHourlyProductionReport(null, null, null, null, req);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, jsonResp.getStatusCode());
        assertFalse(jsonResp.getBody().isSuccess());
        assertEquals(ProductionHourlyLogController.HOURLY_MONITORING_DISABLED_MESSAGE, jsonResp.getBody().getMessage());

        ResponseEntity<?> exportResp = controller.exportHourlyProductionReport(null, null, null, null, req);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exportResp.getStatusCode());

        verifyNoInteractions(reportService, excelService);
    }

    @Test
    @DisplayName("Report controller includes hourly-production type and serves report when enabled")
    void reportController_hourlyEnabled_servesReport() {
        ProductionReportController controller = new ProductionReportController(reportService, excelService);
        controller.setHourlyMonitoringEnabled(true);
        HttpServletRequest req = mock(HttpServletRequest.class);

        ResponseEntity<ApiResponse> typesResp = controller.getReportTypes();
        @SuppressWarnings("unchecked")
        List<Map<String, String>> types = (List<Map<String, String>>) typesResp.getBody().getData();
        assertTrue(types.stream().anyMatch(t -> "hourly-production".equals(t.get("slug"))));

        when(reportService.getHourlyProductionReport(any(), any())).thenReturn(new HourlyProductionReportResponse());
        ResponseEntity<ApiResponse> jsonResp = controller.getHourlyProductionReport(null, null, null, null, req);
        assertEquals(HttpStatus.OK, jsonResp.getStatusCode());
        assertTrue(jsonResp.getBody().isSuccess());
    }
}
