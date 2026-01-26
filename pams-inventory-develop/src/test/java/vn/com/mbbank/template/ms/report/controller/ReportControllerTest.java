package vn.com.mbbank.template.ms.report.controller;

import com.smart.report.controller.ReportController;
import com.smart.report.model.request.*;
import com.smart.report.model.response.ReportCommonResponse;
import com.smart.report.model.response.RpInventoryResponse;
import com.smart.report.model.response.RpWarehouseResponse;
import com.smart.report.service.ReportService;
import com.smart.client.utils.ResponseData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReportControllerTest {

    @InjectMocks
    ReportController reportController;

    @Mock
    ReportService reportService;

    @Test
    void exportReport_Success() throws Exception {
        // Given
        byte[] mockData = "excel data".getBytes();
        ReportRequest request = new ReportRequest();
        when(reportService.reportReturn(any(ReportRequest.class))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_TYPE));
    }

    @Test
    void exportReport_Exception() throws Exception {
        // Given
        ReportRequest request = new ReportRequest();
        when(reportService.reportReturn(any(ReportRequest.class))).thenThrow(new RuntimeException("Test error"));

        // When
        ResponseEntity<byte[]> response = reportController.exportReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void exportInventoryReport_Success() throws Exception {
        // Given
        byte[] mockData = "inventory data".getBytes();
        ReportRequest request = new ReportRequest();
        when(reportService.inventoryReport(any(ReportRequest.class))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportInventoryReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void exportInventoryReport_Exception() throws Exception {
        // Given
        ReportRequest request = new ReportRequest();
        when(reportService.inventoryReport(any(ReportRequest.class))).thenThrow(new RuntimeException("Test error"));

        // When
        ResponseEntity<byte[]> response = reportController.exportInventoryReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void exportWarehouseInventoryReport_Success() throws Exception {
        // Given
        byte[] mockData = "warehouse inventory data".getBytes();
        ReportRequest request = new ReportRequest();
        when(reportService.warehouseInventoryReport(any(ReportRequest.class))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportWarehouseInventoryReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void exportWarehouseInventoryReport_Exception() throws Exception {
        // Given
        ReportRequest request = new ReportRequest();
        when(reportService.warehouseInventoryReport(any(ReportRequest.class))).thenThrow(new RuntimeException("Test error"));

        // When
        ResponseEntity<byte[]> response = reportController.exportWarehouseInventoryReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void exportWarehouseReceiveReport_Success() throws Exception {
        // Given
        byte[] mockData = "warehouse receive data".getBytes();
        ReportRequest request = new ReportRequest();
        when(reportService.warehouseReceiveReport(any(ReportRequest.class))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportWarehouseReceiveReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
        assertEquals("attachment; filename=BAO_CAO_NHAP_KHO.xlsx",
                response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION));
    }

    @Test
    void exportWarehouseReceiveReport_Exception() throws Exception {
        // Given
        ReportRequest request = new ReportRequest();
        when(reportService.warehouseReceiveReport(any(ReportRequest.class))).thenThrow(new RuntimeException("Test error"));

        // When
        ResponseEntity<byte[]> response = reportController.exportWarehouseReceiveReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void exportMaterialExportReport_Success() throws Exception {
        // Given
        byte[] mockData = "material export data".getBytes();
        ReportRequest request = new ReportRequest();
        when(reportService.materialExportReport(any(ReportRequest.class))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportMaterialExportReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void exportMaterialExportReport_Exception() throws Exception {
        // Given
        ReportRequest request = new ReportRequest();
        when(reportService.materialExportReport(any(ReportRequest.class))).thenThrow(new RuntimeException("Test error"));

        // When
        ResponseEntity<byte[]> response = reportController.exportMaterialExportReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void reportCommonItem_Success() {
        // Given
        Object mockCommonItem = new Object();
        when(reportService.findReportCommonItem()).thenReturn((ReportCommonResponse) mockCommonItem);

        // When
        ResponseEntity<ResponseData<Object>> response = reportController.reportCommonItem();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void exportReportDay_Success() throws IOException {
        // Given
        String startTime = "12/04/2025";
        String endTime = "14/05/2025";
        List<Long> listWarehouseId = Arrays.asList(1L, 2L);
        List<Map<String, Object>> mockData = Arrays.asList(new HashMap<>(), new HashMap<>());
        when(reportService.exportReportDay(eq(startTime), eq(endTime), eq(listWarehouseId))).thenReturn(mockData);

        // When
        ResponseEntity<ResponseData<Object>> response = reportController.exportReportDay(startTime, endTime, listWarehouseId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void exportReportMonth_Success() throws IOException {
        // Given
        Long warehouseId = 1L;
        String month = "05/2025";
        byte[] mockData = "month report".getBytes();
        when(reportService.exportReportMonth(eq(warehouseId), eq(month))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportReportMonth(warehouseId, month);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void exportCardErrorPrint_Success() throws IOException {
        // Given
        String startTime = "12/04/2025";
        String endTime = "14/05/2025";
        List<Long> warehouseIds = Arrays.asList(1L, 2L);
        byte[] mockData = "card error data".getBytes();
        when(reportService.exportCardErrorPrint(eq(warehouseIds), eq(startTime), eq(endTime))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportCardErrorPrint(startTime, endTime, warehouseIds);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void exportInventoryPrint_Success() throws IOException {
        // Given
        List<Long> warehouseIds = Arrays.asList(1L, 2L);
        String dateTo = "14/05/2025";
        byte[] mockData = "inventory print data".getBytes();
        when(reportService.exportInventoryPrint(eq(warehouseIds), eq(dateTo))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportInventoryPrint(warehouseIds, dateTo);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void findAllWarehouse_Success() {
        // Given
        RpWarehouseSearchRequest request = new RpWarehouseSearchRequest();
        Page<RpWarehouseResponse> mockPage = new PageImpl<>(Arrays.asList(new RpWarehouseResponse(), new RpWarehouseResponse()));
        when(reportService.findAllWarehouse(any(RpWarehouseSearchRequest.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<RpWarehouseResponse>>> response = reportController.findAllWarehouse(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().getContent().size());
    }

    @Test
    void findInventoryInWarehouse_Success() {
        // Given
        RpInventorySearchRequest request = new RpInventorySearchRequest();
        Page<RpInventoryResponse> mockPage = new PageImpl<>(Arrays.asList(new RpInventoryResponse(), new RpInventoryResponse()));
        when(reportService.findAllInventoryInWarehouse(any(RpInventorySearchRequest.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<RpInventoryResponse>>> response = reportController.findInventoryInWarehouse(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().getContent().size());
    }

    @Test
    void exportReportInventoryAccounting_Success() throws IOException {
        // Given
        InventoryAccountingRequest request = new InventoryAccountingRequest();
        byte[] mockData = "inventory accounting data".getBytes();
        when(reportService.exportReportInventoryAccounting(any(InventoryAccountingRequest.class))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportReportInventoryAccounting(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_TYPE));
    }

    @Test
    void testExportReportWorkpiece_Success() throws Exception {
        // Given
        byte[] mockData = "workpiece data".getBytes();
        ReportRequest request = new ReportRequest();
        when(reportService.inventoryWorkpieceReport(any(ReportRequest.class))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportReportWorkpiece(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
        assertEquals("attachment; filename=BAO_CAO_KIEM_KE_PHOI_THE.xlsx",
                response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION));
    }

    @Test
    void testExportReportWorkpiece_Exception() throws Exception {
        // Given
        ReportRequest request = new ReportRequest();
        when(reportService.inventoryWorkpieceReport(any(ReportRequest.class))).thenThrow(new RuntimeException("Test error"));

        // When
        ResponseEntity<byte[]> response = reportController.exportReportWorkpiece(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testExportHoReport_Success() throws Exception {
        // Given
        byte[] mockData = "ho report data".getBytes();
        ReportRequest request = new ReportRequest();
        when(reportService.HOReport(any(ReportRequest.class))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportHoReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void testExportHoReport_Exception() throws Exception {
        // Given
        ReportRequest request = new ReportRequest();
        when(reportService.HOReport(any(ReportRequest.class))).thenThrow(new RuntimeException("Test error"));

        // When
        ResponseEntity<byte[]> response = reportController.exportHoReport(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testExportReportYear_Success() throws IOException {
        // Given
        RequestBaoCaoNam request = new RequestBaoCaoNam();
        request.setWarehouseId(1L);
        request.setStartDate("01/01/2025");
        request.setEndDate("31/12/2025");
        request.setCardGroup("GROUP_A");
        request.setCommodityCodeL2("CODE_123");

        byte[] mockData = "year report data".getBytes();
        when(reportService.exportReportYear(eq(1L), eq("01/01/2025"), eq("31/12/2025"), eq("GROUP_A"), eq("CODE_123")))
                .thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportReportYear(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void exportReportDay_WithEmptyParameters() throws IOException {
        // Given
        String startTime = "";
        String endTime = "";
        List<Long> listWarehouseId = Arrays.asList();
        List<Map<String, Object>> mockData = Arrays.asList();
        when(reportService.exportReportDay(eq(startTime), eq(endTime), eq(listWarehouseId))).thenReturn(mockData);

        // When
        ResponseEntity<ResponseData<Object>> response = reportController.exportReportDay(startTime, endTime, listWarehouseId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void exportReportMonth_WithNullParameters() throws IOException {
        // Given
        byte[] mockData = new byte[0];
        when(reportService.exportReportMonth(isNull(), isNull())).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportReportMonth(null, null);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }

    @Test
    void exportCardErrorPrint_WithNullWarehouseIds() throws IOException {
        // Given
        String startTime = "12/04/2025";
        String endTime = "14/05/2025";
        byte[] mockData = "card error data".getBytes();
        when(reportService.exportCardErrorPrint(isNull(), eq(startTime), eq(endTime))).thenReturn(mockData);

        // When
        ResponseEntity<byte[]> response = reportController.exportCardErrorPrint(startTime, endTime, null);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(mockData, response.getBody());
    }


}