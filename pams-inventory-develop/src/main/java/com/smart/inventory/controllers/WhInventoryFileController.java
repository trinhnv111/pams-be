package com.smart.inventory.controllers;

import com.smart.client.utils.BaseResponseFile;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.smart.constants.Role;
import com.smart.client.utils.ResponseUtils;
import com.smart.inventory.dto.request.ConditionExportInventory;
import com.smart.inventory.dto.request.SearchWhInventoryFileRequest;
import com.smart.inventory.dto.request.UploadInventoryFileRequest;
import com.smart.inventory.services.WhInventoryFileService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = Role.V1_WH_INVENTORY_FILE)
public class WhInventoryFileController {

    private final WhInventoryFileService whInventoryFileService;

    @PostMapping
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE, scope = Role.Scope.SCOPE_CREATE)
    public Object save(@RequestPart(value = "data") UploadInventoryFileRequest request,
                       @RequestPart(value = "file") MultipartFile file) {
        return ResponseUtils.success(whInventoryFileService.save(request, file));
    }

    @GetMapping
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE, scope = Role.Scope.SCOPE_VIEW)
    public Object search(@Validated SearchWhInventoryFileRequest request) {
        return ResponseUtils.success(whInventoryFileService.search(request));
    }

    @PostMapping(value = "/export-inventory")
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE + "/export-inventory", scope = Role.Scope.SCOPE_EXPORT)
    public ResponseEntity<byte[]> exportReasonLeaveWork(@RequestBody ConditionExportInventory conditionExportInventory) throws IOException {
        return whInventoryFileService.export(conditionExportInventory);
    }

    @GetMapping(value = "/detail/{id}/{type}")
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE + "/detail/{id}", scope = Role.Scope.SCOPE_VIEW)
    public Object details(@PathVariable Integer id, @PathVariable Integer type) {
        return ResponseUtils.success(whInventoryFileService.details(id, type));
    }

    @PostMapping(value = "/upload/{id}")
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE + "/upload/{id}", scope = Role.Scope.SCOPE_UPLOAD)
    public Object upload(@PathVariable Integer id, @RequestPart(value = "file") MultipartFile file) {
        whInventoryFileService.uploadFile(file, id);
        return ResponseUtils.success();
    }

    @PostMapping(value = "/export-in-cn-pgd")
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE + "/export-in-cn-pgd", scope = Role.Scope.SCOPE_EXPORT)
    public ResponseEntity<byte[]> exportInventory(@RequestBody ConditionExportInventory conditionExportInventory) {
        return whInventoryFileService.exportInventoryInCNOrPGD(conditionExportInventory);
    }

    @PostMapping("/download-file")
    public ResponseEntity<Object> downloadAttachment(
            @RequestParam Long attachmentId
    ) {
        BaseResponseFile responseFile = whInventoryFileService.downloadAttachment(attachmentId);
        return ResponseUtils.getResponseStreamingFile(responseFile);
    }

    @PostMapping("/export-excel")
    public ResponseEntity<byte[]> exportExcel() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Data");

        // Tạo dữ liệu mẫu trong Excel
        Row row = sheet.createRow(0);
        row.createCell(0).setCellValue("Hello, Excel!");

        // Ghi dữ liệu vào ByteArrayOutputStream
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        byte[] excelData = outputStream.toByteArray();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelData);
    }
}


