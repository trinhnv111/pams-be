package com.smart.manage_warehouse.controller;

import com.smart.client.utils.BaseResponseFile;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatInventoryDTO;
import com.smart.manage_warehouse.model.dto.CatWarehouseDTO;
import com.smart.manage_warehouse.model.request.WarehouseSearchRequest;
import com.smart.manage_warehouse.service.CatInventoryService;
import com.smart.manage_warehouse.service.CatWarehouseService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/manage-warehouse")
public class CatWarehouseController {

    final CatWarehouseService catWarehouseService;
    private final CatInventoryService catInventoryService;

    //    @GetMapping()
//    @Operation(summary = "Tìm kiếm danh sách kho")
//    public ResponseEntity<ResponseData<Page<CatWarehouseDTO>>> search(WarehouseSearchRequest request, Pageable pageable) {
//        return ResponseUtils.success(catWarehouseService.search(request, pageable));
//    }
    @GetMapping()
    @Operation(summary = "Tìm kiếm danh sách kho")
    public ResponseEntity<ResponseData<Page<CatWarehouseDTO>>> search(
            @ModelAttribute WarehouseSearchRequest request,
            Pageable pageable) {
        return ResponseUtils.success(catWarehouseService.search(request, pageable));
    }

    @GetMapping("/common-info")
    @Operation(summary = "danh sách kho")
    public ResponseEntity<ResponseData<List<CatWarehouseDTO>>> findCommonInfo() {
        return ResponseUtils.success(catWarehouseService.findGeneralInfo());
    }

    @GetMapping("/export-excel")
    @Operation(summary = "Xuất file excel danh sách Kho")
    public ResponseEntity<Object> exportExcel(WarehouseSearchRequest request) {
        byte[] excelContent = catWarehouseService.exportExcel(request);
        BaseResponseFile responseFile = new BaseResponseFile(
                excelContent,
                "DANH_SACH_KHO.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        return ResponseUtils.getResponseStreamingFile(responseFile);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Chi tiet kho")
    public ResponseEntity<ResponseData<CatWarehouse>> findById(@PathVariable Integer id) {
        return ResponseUtils.success(catWarehouseService.findById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xoa kho")
    public ResponseEntity<ResponseData<CatWarehouse>> delete(@PathVariable Integer id) {
        return ResponseUtils.success(catWarehouseService.delete(id));
    }

    @PostMapping()
    @Operation(summary = "Tao moi kho")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<CatWarehouse>> create(@RequestBody CatWarehouseDTO dto) {
        return ResponseUtils.success(catWarehouseService.create(dto));
    }

    @PostMapping("/update-status")
    @Operation(summary = "Cap nhat trang thai kho")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<CatWarehouse>> updateStatus(@RequestBody CatWarehouseDTO dto) {
        return ResponseUtils.success(catWarehouseService.updateStatus(dto));
    }

    @GetMapping("/by-warehouse")
    @Operation(summary = "Kiem tra ton kho")
    public ResponseEntity<Page<CatInventoryDTO>> getInventoriesByWarehouseName(
            @RequestParam String warehouseName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> inventories = catInventoryService.getInventoriesByWarehouseName(warehouseName, pageable);
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/by-warehouseId")
    @Operation(summary = "Hien thi chi tiet hang hoa theo warehouseID")
    public ResponseEntity<Page<CatInventoryDTO>> getInventoriesByWarehouseID(
            @RequestParam Integer warehouseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> inventories = catInventoryService.getInventoriesByWarehouseID(warehouseId, pageable);
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/search")
    @Operation(summary = "Tim kiem ma/ten hang hoa")
    public ResponseEntity<Page<CatInventoryDTO>> searchInventory(
            @RequestParam Integer warehouseId,
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> result = catInventoryService.searchInventory(warehouseId, keyword, pageable);

        if (result.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/detail-import-inventory/search")
    @Operation(summary = "Tim kiem chi tiết từng lần nhập kho theo hàng hóa")
    public ResponseEntity<Page<CatInventoryDTO>> searchInventoryDetailImport(
            @RequestParam Integer warehouseId,
            @RequestParam String commodityCodeL2,
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> result = catInventoryService.searchInventoryDetailImport(warehouseId, commodityCodeL2, keyword, pageable);

        if (result.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(result);
    }

}

