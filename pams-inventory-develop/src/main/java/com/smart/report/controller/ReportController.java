package com.smart.report.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.report.model.request.*;
import com.smart.report.model.response.RpInventoryResponse;
import com.smart.report.model.response.RpWarehouseResponse;
import com.smart.report.service.ReportService;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/report")
@Slf4j
public class ReportController {

    final ReportService reportService;

    @PostMapping("/report-return")
    public ResponseEntity<byte[]> exportReport(@RequestBody ReportRequest request) {
        try {
            // Gọi service để xuất dữ liệu Excel
            byte[] excelData = reportService.reportReturn(request);

            // Thiết lập header HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ReturnReceipts.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            // Trả về file Excel dưới dạng byte array
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            // Xử lý lỗi
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/report-inventory")
    public ResponseEntity<byte[]> exportInventoryReport(@RequestBody ReportRequest request) {
        try {
            // Gọi service để xuất dữ liệu Excel
            byte[] excelData = reportService.inventoryReport(request);

            // Thiết lập header HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ReturnReceipts.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            // Trả về file Excel dưới dạng byte array
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            // Xử lý lỗi
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/warehouse-inventory")
    public ResponseEntity<byte[]> exportWarehouseInventoryReport(@RequestBody ReportRequest request) {
        try {
            // Gọi service để xuất dữ liệu Excel
            byte[] excelData = reportService.warehouseInventoryReport(request);

            // Thiết lập header HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ReturnReceipts.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            // Trả về file Excel dưới dạng byte array
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            // Xử lý lỗi
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/warehouse-receive")
    public ResponseEntity<byte[]> exportWarehouseReceiveReport(@RequestBody ReportRequest request) {
        try {
            // Gọi service để xuất dữ liệu Excel
            byte[] excelData = reportService.warehouseReceiveReport(request);

            // Thiết lập header HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=BAO_CAO_NHAP_KHO.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            // Trả về file Excel dưới dạng byte array
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            // Xử lý lỗi
            log.error("Loi warehouse-receive : {} " , e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/material-export")
    public ResponseEntity<byte[]> exportMaterialExportReport(@RequestBody ReportRequest request) {
        try {
            // Gọi service để xuất dữ liệu Excel
            byte[] excelData = reportService.materialExportReport(request);

            // Thiết lập header HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=BAO_CAO_NHAP_KHO.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            // Trả về file Excel dưới dạng byte array
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            // Xử lý lỗi
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }


    @GetMapping("/report-common-item")
    @Operation(summary = "Lấy thông tin cbx tại report")
    public ResponseEntity<ResponseData<Object>> reportCommonItem() {
        return ResponseUtils.success(reportService.findReportCommonItem());
    }

    @GetMapping("/export-report-day")
    public ResponseEntity<ResponseData<Object>> exportReportDay(
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam List<Long> listWarehouseId
    ) throws IOException {
        List<Map<String, Object>> excelData = reportService.exportReportDay(startTime, endTime, listWarehouseId);
        return ResponseUtils.success(excelData);
    }

//    @GetMapping("/export-report-month")
//    public ResponseEntity<byte[]> exportReportMonth(
//            @RequestParam List<Long> warehouseIds,
//            @RequestParam String month
//
//    ) throws IOException {
//        byte[] excelData = reportService.exportReportMonth(warehouseIds, month);
//        return new ResponseEntity<>(excelData, HttpStatus.OK);
//    }

    @PostMapping("/export-report-month1")
    @Operation(summary = "Xuất báo cáo xuất nhập tồn theo tháng")
    public ResponseEntity<byte[]> exportReportMonth1(
            @Valid @RequestBody ExportReportMonthRequest request
    ) throws IOException {
        byte[] excelData = reportService.exportReportMonth1(request);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=BAO_CAO_XUAT_NHAP_TON_THANG.xlsx");
        headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        
        return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
    }

    @PostMapping("/export-inventory-in-out-stock")
        @Operation(summary = "Xuất báo cáo tổng hợp nhập xuất tồn nguyên vật liệu thẻ")
    public ResponseEntity<byte[]> exportInventoryInOutStock(
            @Valid @RequestBody ExportInventoryInOutStockRequest request
    ) throws IOException {
        byte[] excelData = reportService.exportInventoryInOutStock(request);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=BC_TONG_HOP_XUAT_NHAP_TON.xlsx");
        headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        
        return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
    }


    @GetMapping("/export-card-error-print")
    public ResponseEntity<byte[]> exportCardErrorPrint(
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam List<Long> warehouseIds
    ) throws IOException {
        byte[] data = reportService.exportCardErrorPrint(warehouseIds, startTime, endTime);
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    @GetMapping("/export-inventory-print")
    public ResponseEntity<byte[]> exportInventoryPrint(
            @RequestParam List<Long> warehouseIds,
            @RequestParam String dateTo

    ) throws IOException {
        byte[] excelData = reportService.exportInventoryPrint(warehouseIds, dateTo);
        return new ResponseEntity<>(excelData, HttpStatus.OK);
    }

    @PostMapping("/find-all-warehouse")
    @Operation(summary = "Tìm kiếm tên kho")
    public ResponseEntity<ResponseData<Page<RpWarehouseResponse>>> findAllWarehouse(
            @RequestBody RpWarehouseSearchRequest request) {
        return ResponseUtils.success(reportService.findAllWarehouse(request));
    }

    @PostMapping("/find-inventory-in-warehouse")
    @Operation(summary = "Tìm kiếm hàng hóa trong kho")
    public ResponseEntity<ResponseData<Page<RpInventoryResponse>>> findInventoryInWarehouse(
            @RequestBody RpInventorySearchRequest request) {
        return ResponseUtils.success(reportService.findAllInventoryInWarehouse(request));
    }

    @PostMapping("/inventory-accounting")
    @Operation(summary = "Xuất báo cáo kiểm kê kho - kế toán")
    public ResponseEntity<byte[]> exportReportInventoryAccounting(@RequestBody InventoryAccountingRequest request)
            throws IOException {
        byte[] excelData = reportService.exportReportInventoryAccounting(request);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=BAO_CAO_KE_TOAN_PHOI_AN_PHAM.xlsx");
        headers.add(HttpHeaders.CONTENT_TYPE,
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }

    @PostMapping("/inventory-workpiece")
    public ResponseEntity<byte[]> exportReportWorkpiece(@RequestBody ReportRequest request) {
        try {
            byte[] excelData = reportService.inventoryWorkpieceReport(request);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=BAO_CAO_KIEM_KE_PHOI_THE.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/ho-report")
    public ResponseEntity<byte[]> exportHoReport(@RequestBody ReportRequest request) {
        try {
            byte[] excelData = reportService.HOReport(request);
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ReturnReceipts.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

//    @PostMapping("/inventory-workpiece/export-pdf")
//    public ResponseEntity<byte[]> exportPdf(@RequestBody ReportRequest request) throws IOException, OfficeException {
//        final DocumentFormat targetFormat = DefaultDocumentFormatRegistry.getFormatByExtension("pdf");
//
//        if (targetFormat == null) {
//            throw new IllegalStateException("Không thể tìm thấy định dạng PDF trong DocumentFormatRegistry");
//        }
//
//        String fileName = "danhSachKho.pdf";
//
//        // Tạo báo cáo trước khi gọi convertService
//        byte[] reportData = reportService.inventoryWorkpieceReport(request);
//        byte[] fileBytes = convertService.exportPdf(reportData);
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
//                .contentType(MediaType.parseMediaType(targetFormat.getMediaType()))
//                .body(fileBytes);
//    }

    @PostMapping("/export-report-year")
    public ResponseEntity<byte[]> exportReportYear(
            @RequestBody RequestBaoCaoNam requets) throws IOException {
        byte[] excelData = reportService.exportReportYear(requets.getWarehouseId(), requets.getStartDate(),
                requets.getEndDate(), requets.getCardGroup(), requets.getCommodityCodeL2());
        return new ResponseEntity<>(excelData, HttpStatus.OK);
    }



}

