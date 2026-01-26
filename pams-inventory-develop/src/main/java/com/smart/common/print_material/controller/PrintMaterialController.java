package com.smart.common.print_material.controller;

import com.smart.client.exceptions.ApplicationException;
import com.smart.constants.Role;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.common.print_material.model.dto.PMCommodityTypeCategoryDto;
import com.smart.common.print_material.model.dto.PMCommonDto;
import com.smart.common.print_material.model.request.PMSearchRequest;
import com.smart.common.print_material.service.PrintMaterialService;
import com.smart.disposal_usage.model.dto.IResponseCommodityConfigDc;

import java.io.ByteArrayOutputStream;
import java.util.List;

@RequiredArgsConstructor
@RequestMapping(Role.V1_PRINT_MATERIAL)
@RestController
public class PrintMaterialController {
    private final PrintMaterialService printMaterialService;

    @PostMapping("/find-commodity-type-category-with-level3")
    @Operation(summary = "Lấy danh sách hàng hóa cấp 2")
    public ResponseEntity<ResponseData<List<PMCommodityTypeCategoryDto>>> findCommodityTypeCategoryWithLevel3(
            @RequestParam String searchText) {
        List<PMCommodityTypeCategoryDto> result = printMaterialService.findCommodityTypeCategoryWithLevel3(searchText);
        return ResponseUtils.success(result);
    }

    @PostMapping("/find-print-material")
    @Operation(summary = "Lấy danh sách chi tiết ấn phẩm")
    public ResponseEntity<ResponseData<List<PMCommodityTypeCategoryDto>>> findPrintMaterial(
            @RequestParam String searchText) {
        List<PMCommodityTypeCategoryDto> result = printMaterialService.findPrintMaterial(searchText);
        return ResponseUtils.success(result);
    }

    @PostMapping("/get-details")
    @Operation(summary = "Lấy chi tiết cấu hình của 1 hàng hóa")
    public ResponseEntity<ResponseData<List<PMCommodityConfigDetailDto>>> findByCommodityCode(
            @RequestParam String commodityCode, @RequestParam String printLocation) {
        List<PMCommodityConfigDetailDto> result = printMaterialService.findByCommodityCode(commodityCode, printLocation);
        return ResponseUtils.success(result);
    }

    @PostMapping("/get-details-for-dc")
    @Operation(summary = "Lấy chi tiết cấu hình của 1 hàng hóa")
    public ResponseEntity<ResponseData<List<PMCommodityConfigDetailDto>>> findByCommodityCodeForDc(
            @RequestParam String commodityCode, @RequestParam String printLocation) {
        List<PMCommodityConfigDetailDto> result = printMaterialService.findByCommodityCodeForDc(commodityCode, printLocation);
        return ResponseUtils.success(result);
    }

    @PostMapping("/get-list-details-for-dc")
    @Operation(summary = "Lấy chi tiết cấu hình của 1 hàng hóa")
    public ResponseEntity<ResponseData<List<IResponseCommodityConfigDc.Response>>> findByListCommodityCodeForDc(
            @RequestBody List<IResponseCommodityConfigDc.Request> req) {
        List<IResponseCommodityConfigDc.Response> result = printMaterialService.findByListCommodityCodeForDc(req);
        return ResponseUtils.success(result);
    }

    @PostMapping("/save")
    @Operation(summary = "Thêm mới cấu hình ấn phẩm")
    public ResponseEntity<ResponseData<Void>> saveCommodityConfigDetails(
            @RequestParam String commodityCode,
            @RequestParam String printLocation,
            @RequestBody List<PMCommodityConfigDetailDto> details) {
        try {
            printMaterialService.saveCommodityConfigDetails(commodityCode, printLocation, details);
            return ResponseUtils.success();
        } catch (Exception e) {
            return ResponseUtils.error(500, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/update")
    @Operation(summary = "Cập nhật cấu hình ấn phẩm")
    public ResponseEntity<ResponseData<Void>> updateCommodityConfigDetails(
            @RequestParam String commodityCode,
            @RequestParam String printLocation,
            @RequestBody List<PMCommodityConfigDetailDto> details) {
        try {
            printMaterialService.updateCommodityConfigDetails(commodityCode, printLocation, details);
            return ResponseUtils.success();
        } catch (Exception e) {
            return ResponseUtils.error(500, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/delete-config-detail/{id}")
    @Operation(summary = "Xóa chi tiết cấu hình ấn phẩm")
    public ResponseEntity<ResponseData<Void>> deleteConfigDetail(@PathVariable Long id) {
        try {
            printMaterialService.deleteCommodityConfigDetail(id);
            return ResponseUtils.success(null);
        } catch (Exception e) {
            return ResponseUtils.error(500, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/search")
    @Operation(summary = "Lấy danh sách các loại hàng hóa đã được cấu hình")
    public ResponseEntity<ResponseData<Page<PMCommodityTypeCategoryDto>>> getCommodityTypeCategories(
            @RequestBody PMSearchRequest searchRequest) {
        int page = (searchRequest.getPage() != null) ? searchRequest.getPage() : 0;
        int size = (searchRequest.getSize() != null) ? searchRequest.getSize() : 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<PMCommodityTypeCategoryDto> result = printMaterialService.search(searchRequest.getSearchText(), pageable);
        return ResponseUtils.success(result);
    }

    @GetMapping("/find-group-print-material/{commonType}")
    @Operation(summary = "Danh sách ấn phẩm")
    public ResponseEntity<ResponseData<List<PMCommonDto>>> findGroupPrintMaterial(@PathVariable String commonType) {
        try {
            List<PMCommonDto> result = printMaterialService.findByCommonType(commonType);
            return ResponseUtils.success(result);
        } catch (Exception e) {
            return ResponseUtils.error(500, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/download-template")
    @Operation(summary = "Tải file template import cấu hình ấn phẩm")
    public ResponseEntity<Resource> downloadTemplate() throws Exception {
        Resource resource = new ClassPathResource("template/import/import_cau_hinh_an_pham.xlsx");

        if (!resource.exists()) {
            throw new RuntimeException("File not found: import_cau_hinh_an_pham.xlsx");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=import_cau_hinh_an_pham.xlsx");
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        headers.add(HttpHeaders.PRAGMA, "no-cache");
        headers.add(HttpHeaders.EXPIRES, "0");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(resource.contentLength())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }


    @PostMapping("/import")
    @Operation(summary = "Import danh sách cấu hình ấn phẩm từ file Excel")
    public ResponseEntity<?> importExcel(
            @RequestParam("file") MultipartFile file) {
        ByteArrayOutputStream errorExcel = printMaterialService.importExcel(file);
        if (errorExcel != null) {
            String filename = "ket_qua_import_loi.xlsx";
            ByteArrayResource resource = new ByteArrayResource(errorExcel.toByteArray());

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(resource.contentLength())
                    .body(resource);
        }
        return ResponseUtils.success("Import danh sách cấu hình ấn phẩm thành công!");
    }
    @PostMapping("/export-print-material")
    @Operation(summary = "Xuất danh sach cau hinh an pham")
    public ResponseEntity<byte[]> exportToExcel() {
        try {
            byte[] excelContent = printMaterialService.exportPrintMaterial();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "xuat_excel_cau_hinh_an_pham.xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel: " + e.getMessage());
        }
    }

}
