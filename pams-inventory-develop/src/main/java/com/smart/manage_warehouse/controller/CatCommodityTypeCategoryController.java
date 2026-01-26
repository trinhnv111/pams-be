package com.smart.manage_warehouse.controller;

import com.smart.client.utils.BaseResponseFile;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.utils.ResponseData;

import com.smart.client.utils.ResponseUtils;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryDTO;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryListDTO;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import com.smart.manage_warehouse.service.CatCommodityTypeCategoryService;

@RestController
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/commodityTypeCategory")
@RequiredArgsConstructor
public class CatCommodityTypeCategoryController {

    @Autowired
    private final CatCommodityTypeCategoryService catCommodityTypeCategoryService;

    @GetMapping("/search")
    @Operation(summary = "Tìm kiếm danh sách danh mục hàng hóa và lấy danh sách")
    public Page<CatCommodityTypeCategoryListDTO> search(
            @ModelAttribute CatCommodityTypeCategorySearchRequest filter,
            Pageable pageable) {
        return catCommodityTypeCategoryService.search(filter, pageable);
    }

    @GetMapping("/export")
    @Operation(summary = "Xuất danh sách danh mục hàng hóa ra Excel")
    public ResponseEntity<Object> exportExcel(
            @ModelAttribute CatCommodityTypeCategorySearchRequest request) {
        byte[] excelContent = catCommodityTypeCategoryService.exportExcel(request);
        BaseResponseFile responseFile = new BaseResponseFile(
                excelContent,
                "DANH_SACH_DANH_MUC_HANG_HOA_DICH_VU_LEVEL_2.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        return ResponseUtils.getResponseStreamingFile(responseFile);
    }

    @PostMapping("/import")
    @Operation(summary = "Import danh sách danh mục hàng hóa từ file Excel")
    public ResponseEntity<ResponseData<String>> importExcel(
            @RequestParam("file") MultipartFile file) {
        catCommodityTypeCategoryService.importExcel(file);
        return ResponseUtils.success("Import danh sách danh mục hàng hóa thành công!");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Chi tiết hàng hoá dịch vụ cấp 2")
    public ResponseEntity<CatCommodityTypeCategoryDTO> getDetailById(@PathVariable("id") Integer id) {
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.getDetailById(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @Operation(summary = "Create/Update hàng hoá dịch vụ")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<CatCommodityTypeCategoryDTO> save(@RequestBody CatCommodityTypeCategoryDTO dto) {
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(dto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xoá danh muc dich vu hang hoa cap 2")
    public ResponseEntity<ResponseData<Boolean>> delete(@PathVariable Integer id) {
        return ResponseUtils.success(catCommodityTypeCategoryService.delete(id));
    }

    @GetMapping("/download-template")
    public ResponseEntity<Resource> downloadTemplate() throws Exception {
        Resource resource = new ClassPathResource("template/template_HHDV_Level2.xlsx");

        if (!resource.exists()) {
            throw new RuntimeException("File not found: template_HHDV_Level2.xlsx");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=template_HHDV_Level2.xlsx");
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        headers.add(HttpHeaders.PRAGMA, "no-cache");
        headers.add(HttpHeaders.EXPIRES, "0");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(resource.contentLength())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}

