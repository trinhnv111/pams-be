package com.smart.warehouse_return.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.warehouse_return.entity.RrCommodityTypeCategory;
import com.smart.warehouse_return.entity.RrReturnReceipt;
import com.smart.warehouse_return.model.dto.*;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
import com.smart.warehouse_return.model.request.ReturnReceiptRequest;
import com.smart.warehouse_return.services.RrHistoryService;
import com.smart.warehouse_return.services.RrReturnReceiptService;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;


@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/return")
public class RrReturnReceiptControllers {

    private final RrReturnReceiptService returnReceiptService;
    private final RrHistoryService rrHistoryService;

    @GetMapping("/{id}/list-history")
    @Operation(summary = "Lấy danh sách lịch sử cập nhật")
    public ResponseEntity<ResponseData<Page<RrHistoryDTO>>> getListHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseUtils.success(rrHistoryService.getListHistory(id, pageable));
    }

    @GetMapping("/get-all-common-type")
    @Operation(summary = "lấy hết danh sách hàng hóa")
    public ResponseEntity<ResponseData<List<RrCommodityTypeCategory>>> getCommodityType(@RequestParam Integer warehouseId) {
        return ResponseUtils.success(returnReceiptService.findAllByLevel(warehouseId));
    }

    @PostMapping("/search")
    @Operation(summary = "Tìm kiếm phiếu tái nhập")
    public ResponseEntity<ResponseData<Page<ReturnReceiptDto>>> search(
            @RequestBody ReturnReceiptRequest request) {
        return ResponseUtils.success(returnReceiptService.search(request));
    }

    @GetMapping("/delete/{id}")
    public ResponseEntity<ResponseData<Void>> delete(@PathVariable Integer id) {
        returnReceiptService.softDelete(id);
        return ResponseUtils.success();
    }

    @GetMapping("/get-detail/{id}")
    @Operation(summary = "Lấy chi tiết phiếu tái nhập")
    public ResponseEntity<ResponseData<ReturnReceiptGeneralInformationProjection>> getDetail(@PathVariable Integer id) {
        return ResponseUtils.success(returnReceiptService.getGeneralInformationById(id));
    }

    @Operation(summary = "Thêm mới phiếu tái nhập")
    @PostMapping("/create")
    public ResponseEntity<ResponseData<RrReturnReceipt>> create(@RequestBody ReturnReceiptRequest request) {
        return ResponseUtils.success(returnReceiptService.create(request));
    }

    @Operation(summary = "Lấy danh sách thông tin chung của phiếu nhập kho")
    @GetMapping("/genera-info")
    public ResponseEntity<ResponseData<ReturnReceiptSaveDTO>> findGeneraInformation() {
        return ResponseUtils.success(returnReceiptService.findGeneraInformation());
    }

    @Operation(summary = "Thêm mới phiếu nhập kho step 2 detail")
    @PostMapping("/create-step-2")
    public ResponseEntity<ResponseData<Object>> createDetails(@RequestBody List<ReceiptDetailDTO> request) {
        returnReceiptService.createStep2(request);
        return ResponseUtils.success("Các phiếu nhập kho đã được xử lý thành công!");
    }

    @PostMapping("/search-detail")
    @Operation(summary = "Tìm kiếm danh sách phiếu tái nhập")
    public ResponseEntity<ResponseData<Page<ReturnReceiptDetailDto>>> searchDetail(
            @RequestBody ReturnReceiptDetailSearchRequest request) {
        return ResponseUtils.success(returnReceiptService.searchDetail(request));
    }
    @PostMapping("update-status/{Id}/{status}")
    @Operation(summary = "Cập nhật trạng thái")
    public ResponseEntity<ResponseData<Void>> updateStatus(@PathVariable Long Id, @PathVariable Integer status) {
        returnReceiptService.updateStatus(Id,status);
        return ResponseUtils.success();
    }
    @PostMapping("/{id}/create/import")
    @Operation(summary = "Lưu chi tiết phiếu điều chuyển từ file excel")
    public ResponseEntity<ResponseData<InputStream>> saveTransfersDetailImport(@PathVariable Integer id ,@RequestParam("idImport") boolean idImport, @RequestParam("file") MultipartFile file)
            throws IOException, ApplicationException {
        return ResponseUtils.success(returnReceiptService.importFileExcel(id, idImport, file));
    }

    @Operation(summary = "Trả template file excel")
    @GetMapping("/download-template")
    public ResponseEntity<Resource> downloadTemplate(@RequestParam("idImport") boolean idImport) {
        try {
            String fileName = idImport ? "template_ds_tai_nhap_co_id.xlsx" : "template_ds_tai_nhap_khong_co_id.xlsx";
            Resource resource = new ClassPathResource("template/" + fileName);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                    .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/get-quantity-order-code")
    @Operation(summary = "Lấy số lượng đơn giá theo orderCode")
    public ResponseEntity<ResponseData<Object>> getQuantityByTransferOrder(@RequestParam String orderCode) {
        return ResponseUtils.success(returnReceiptService.getQuantityByTransferOrder(orderCode));
    }

    @PostMapping("/export")
    @Operation(summary = "Xuất file excel danh sách phiếu nhập")
    public ResponseEntity<byte[]> exportExcel(@RequestBody ReturnReceiptRequest request) {
        try {
            // Gọi service để xuất dữ liệu Excel
            byte[] excelData = returnReceiptService.exportToExcelBinary(request);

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

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin chi tiết bản ghi")
    public ResponseEntity<ResponseData<Object>> findById(@PathVariable Integer id) {
        return ResponseUtils.success(returnReceiptService.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update bản ghi ở step 1")
    public ResponseEntity<ResponseData<RrReturnReceipt>> updateStep1(@PathVariable Integer id, @RequestBody ReturnReceiptRequest request) {
        return ResponseUtils.success(returnReceiptService.updateStep1(id, request));
    }
    @PostMapping("update-deleted")
    @Operation(summary = "Cập nhật trạng thái")
    public ResponseEntity<ResponseData<Object>> updateDeleted(@RequestParam Long Id) {
        var result = returnReceiptService.updateDeleted(Id);
        return ResponseUtils.success(result);
    }
}


