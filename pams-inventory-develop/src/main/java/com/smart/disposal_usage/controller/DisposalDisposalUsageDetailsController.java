package com.smart.disposal_usage.controller;

import com.microsoft.sqlserver.jdbc.SQLServerException;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.*;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.disposal_usage.model.request.DataSendApproval;
import com.smart.disposal_usage.model.request.DisposalUsageDetailsSearchParam;
import com.smart.disposal_usage.service.DisposalDisposalUsageDetailsService;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@RequestMapping("/v1.0/disposal-usage-details")
@RestController
@RequiredArgsConstructor
public class DisposalDisposalUsageDetailsController {

    private final DisposalDisposalUsageDetailsService disposalDisposalUsageDetailsService;

    @PostMapping("/get-list-inventory")
    public ResponseEntity<ResponseData<Page<InventoryDto>>>
    getListInventoryByWarehouseIdAndKey(@RequestBody DisposalUsageDetailsSearchParam requestParam) {
        return ResponseUtils.success(disposalDisposalUsageDetailsService.getListInventoryByWarehouseIdAndKey(requestParam));
    }


    @PostMapping("/import-liquidation")
    public ResponseEntity<ResponseData<Void>> importLiquidation( @RequestParam("file") MultipartFile file,
                                                                 @RequestParam String code,
                                                                 @RequestParam String type) {
        disposalDisposalUsageDetailsService.importFileExcel(file, code, type);
        return ResponseUtils.success();
    }

    @GetMapping("/download-template")
    public ResponseEntity<Object> getTemplateLiquidation() {
        byte[] excelContent = disposalDisposalUsageDetailsService.getTemplateLiquidation();
        return ResponseEntity.ok(excelContent);
    }

    @PostMapping("/send-approval")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Object>> sendApproval(@RequestBody DataSendApproval requestParam,
                                                                HttpServletRequest httpRequest) throws SQLServerException {
        disposalDisposalUsageDetailsService.sendApproval(requestParam, GlobalConstant.ACTION_TRINH_PHE_DUYET, httpRequest);
        return ResponseUtils.success("OK");
    }


    @PostMapping("export-document-liquidation")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Object>> exportDocumentLiquidation(@RequestBody LiquidationDetailDto liquidationDto) {
        ExportDocumentDto dto =  disposalDisposalUsageDetailsService.exportDocumentAndSaveDraftLiquidation(liquidationDto);
        return ResponseUtils.success(dto);
    }
    
    @PostMapping("/save-draft-export-using")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<DisposalUsageOrdersDto>> saveDraftExportUsing(@RequestBody DataSendApproval requestParam,
                                                                                     HttpServletRequest httpRequest) throws SQLServerException {
        var result = disposalDisposalUsageDetailsService.sendApproval(requestParam, GlobalConstant.ACTION_TAO_MOI,
                httpRequest);
        return ResponseUtils.success(result);
    }

    @PostMapping("/export_file_export_using")
    public ResponseEntity<ResponseData<Object>> exportFileExportUsing(@RequestParam String code,
                                                                      @RequestParam String type) {
        disposalDisposalUsageDetailsService.exportFileExportUsing(code, type);
        return ResponseUtils.success("OK");
    }

    @Operation(summary = "Trả template file excel")
    @GetMapping("/download-template-custom")
    public ResponseEntity<Resource> downloadTemplateCustom(@RequestParam String originComponentType,
                                                           @RequestParam String importType) {
        try {
            String fileName = "";
            switch (originComponentType) {
                case GlobalConstant.COMPONENT_TYPE_EXPORT_USING: {
                    fileName = switch (importType) {
                        case GlobalConstant.IMPORT_TYPE_IMPORT_BY_SET -> "template_import_by_set.xlsx";
                        case GlobalConstant.IMPORT_TYPE_IMPORT_BY_ODD_LOT -> "template_import_by_odd_lot.xlsx";
                        default -> "";
                    };
                    break;
                }
                default: {
                    break;
                }
            }
            if (Strings.isBlank(fileName)) {
                return ResponseEntity.notFound().build();
            }
            Resource result = disposalDisposalUsageDetailsService
                    .downloadTemplateCustom(originComponentType, importType);
            if (Objects.isNull(result) || !result.exists()) {
                return ResponseEntity.notFound().build();
            }
            String headerValue = "attachment; filename=\"" + fileName + "\"";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, headerValue)
                    .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .header("Access-Control-Expose-Headers", "Content-Disposition")
                    .body(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }


    @PostMapping("/import-export-using")
    public ResponseEntity<ResponseData<DisposalWhDisposalUsageOrders>> importExportUsing(@RequestParam("importType") String importType,
                                                                                          @RequestParam("file") MultipartFile file,
                                                                                          @RequestParam("code") String code,
                                                                                          @RequestParam("currentUser") String currentUser,
                                                                                          HttpServletRequest request) {
        var result = disposalDisposalUsageDetailsService.importExportUsing(importType, file, code, currentUser, request);
        return ResponseUtils.success(result);
    }

    @PostMapping("/get-list-disposal_usage_details_by_code")
    public ResponseEntity<ResponseData<Page<InventoryDto>>>
    getListDataByCode(@RequestBody DisposalUsageDetailsSearchParam requestParam) {
        return ResponseUtils.success(disposalDisposalUsageDetailsService.getListDataByCode(requestParam));
    }


    @PostMapping("/export-report")
    public ResponseEntity<Object> exportReportDisposalUsageOrders (
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam String listCode
    ) throws IOException {
        byte[] excelContent = disposalDisposalUsageDetailsService.exportReport(startTime,endTime,listCode);
        return ResponseEntity.ok(excelContent);
    }

//    private final WriteExcel writeExcel;
//    @Operation(summary = "Trả template file excel")
//    @GetMapping("/testFile")
//    public ResponseEntity<Resource> testFile () {
//        try {
//            var result = writeExcel.exportAllocationTableByUnit("123", 1L);
//            String headerValue = "attachment; filename=\"" + "phanbotheokhoi.xlsx" + "\"";
//            return ResponseEntity.ok()
//                    .header(HttpHeaders.CONTENT_DISPOSITION, headerValue)
//                    .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
//                    .header("Access-Control-Expose-Headers", "Content-Disposition")
//                    .body(result);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return ResponseEntity.ok(null);
//    }

    @Operation(summary = "")
    @GetMapping("/get-list-inventory-for-check")
    public ResponseEntity<List<InventoryDto>> getListInventoryForCheck (@RequestParam String wareHouseId) {
        return ResponseEntity.ok(disposalDisposalUsageDetailsService.getListForCheck(wareHouseId));
    }

    @PostMapping("/get-list-publication")
    public ResponseEntity<ResponseData<Page<InventoryDto>>>
    getListPublicationDetailByWarehouseIdAndKey(@RequestBody DisposalUsageDetailsSearchParam requestParam) {
        return ResponseUtils.success(disposalDisposalUsageDetailsService.getListPublicationDetailByWarehouseIdAndKey(requestParam));
    }

    @PutMapping("/update")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<DisposalUsageDetailsDto>> update(@RequestBody DisposalUsageDetailsDto dto,@RequestParam Long id) {
        return ResponseUtils.success(disposalDisposalUsageDetailsService.updateDisposalUsageDetails(id,dto));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ResponseData<Void>> delete(@RequestParam Long id) {
        disposalDisposalUsageDetailsService.deleteDisposalUsageDetails(id);
        return ResponseUtils.success();
    }

    @PostMapping("/create")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<DisposalUsageDetailsDto>> create(@RequestBody DisposalUsageDetailsDto dto) {
        return ResponseUtils.success(disposalDisposalUsageDetailsService.createDisposalUsageDetails(dto));
    }

    /**
     * API lưu chi tiết hàng hóa trong lệnh xuất dùng
     * @param dto
     * @param action
     * @param currentUser
     * @return
     */
    @PostMapping("/save-export-using-details")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<DisposalUsageDetailsDto>> saveExportUsingDetails(
            @RequestBody DisposalUsageDetailsDto dto
            , @RequestParam String action
            , @RequestParam String currentUser) {
        return ResponseUtils.success(disposalDisposalUsageDetailsService.saveDisposalUsageDetails(dto,action,currentUser));
    }

    /**
     * API lưu chi tiết ấn phẩm trong lệnh xuất dùng
     * @param dto
     * @param action
     * @param currentUser
     * @return
     */
    @PostMapping("/save-publication-export-using")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<WhPublicationDetailDto>> saveWhPublicationDetailDto(
            @RequestBody WhPublicationDetailDto dto
            , @RequestParam String action
            , @RequestParam String currentUser) {
        return ResponseUtils.success(disposalDisposalUsageDetailsService.saveWhPublicationDetailDto(dto,action,currentUser));
    }

    @PostMapping("/submit-transfer-order")
    public ResponseEntity<ResponseData<DisposalWhDisposalUsageOrders>> submitTransferOrder(
            @RequestParam String code) {
        return ResponseUtils.success(disposalDisposalUsageDetailsService.submitTransferOrder(code));
    }

    @PostMapping("/delete-details")
    public ResponseEntity<ResponseData<Object>> deleteDetails(
            @RequestBody List<Integer> ids, @RequestParam String type) {
        disposalDisposalUsageDetailsService.deleteDetails(ids, type);
        return ResponseUtils.success("OK");
    }

    /// CR_049 - BEGIN
    @GetMapping("/export-data-export-using-to-excel")
    public ResponseEntity<ResponseData<Object>> exportDataExportUsingToExcel(@RequestParam String code,
                                                               HttpServletRequest request) {
        disposalDisposalUsageDetailsService.exportDataExportUsingToExcel(code, request);
        return ResponseUtils.success("PENDING");
    }
    /// CR_049 - END

}
