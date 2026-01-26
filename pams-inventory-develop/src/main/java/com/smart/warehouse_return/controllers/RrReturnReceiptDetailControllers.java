package com.smart.warehouse_return.controllers;

import com.smart.warehouse_return.model.dto.RrWarehouseDto;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.warehouse_return.model.dto.CommodityInfoDTO;
import com.smart.warehouse_return.model.dto.ContractOrderDTO;
import com.smart.warehouse_return.model.dto.ReturnReceiptDetailsDTO;
import com.smart.warehouse_return.model.request.AccountingRequest;
import com.smart.warehouse_return.model.request.FeeReportRequest;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
import com.smart.warehouse_return.services.RrReturnReceiptDetailService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/return-receipt-detail")
public class RrReturnReceiptDetailControllers {
    final RrReturnReceiptDetailService rrReturnReceiptDetailService;

    @GetMapping("/get-gl-code")
    @Operation(summary = "Lấy danh sách  GlCode")
    public ResponseEntity<ResponseData<List<String>>> getGlCode() {
        List<String> details = rrReturnReceiptDetailService.findAllByDistinctGlCode();
        return ResponseUtils.success(details);
    }
    @GetMapping("/get-name-card-portal")
    @Operation(summary = "Lấy danh sách  NameCardPortal")
    public ResponseEntity<ResponseData<List<String>>> getNameCardPortal() {
        List<String> details = rrReturnReceiptDetailService.findAllByDistinctNameCardPortal();
        return ResponseUtils.success(details);
    }
    @GetMapping("/get-warehouse-id")
    @Operation(summary = "Lấy danh sách  AssigmentCode")
    public ResponseEntity<ResponseData<Integer>> getWarehouseId(
            @RequestParam("glCode") String glCode) {
        Integer warehouseId = rrReturnReceiptDetailService.findWarehouseIdByGlCode(glCode);
        return ResponseUtils.success(warehouseId);
    }
    @GetMapping("/find-info-by-id")
    @Operation(summary = "Lấy thông tin hàng hóa từ id")
    public ResponseEntity<ResponseData<CommodityInfoDTO>> findInfoById(
            @RequestParam("commodityTypeCategoryId") Integer commodityTypeCategoryId) {
        CommodityInfoDTO rrCommodityTypeCategory = rrReturnReceiptDetailService.findInfoById(commodityTypeCategoryId);
        return ResponseUtils.success(rrCommodityTypeCategory);
    }
    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Lưu chi tiết phiếu tái nhập thủ công")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<?> saveOrUpdate(@RequestBody List<ReturnReceiptDetailsDTO> dtoList) {
        try {
            String result = rrReturnReceiptDetailService.saveOrUpdate(dtoList);
            return ResponseUtils.success(result);
        } catch (ApplicationException e) {
            if (e.getErrors() != null && !e.getErrors().isEmpty()) {
                return ResponseUtils.error(13, e.getMessage(), e.getErrors(), HttpStatus.BAD_REQUEST);
            }
            return ResponseUtils.error(13, e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return ResponseUtils.error(13, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(value = "/save-details-has-tag/import/{returnReceiptId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Lưu chi tiết phiếu tái nhập có id thẻ từ file Excel")
    public ResponseEntity<?> importHasTagFromExcel(
            @PathVariable("returnReceiptId") Integer returnReceiptId,
            @RequestParam("file") MultipartFile file) {
        try {
            String result = rrReturnReceiptDetailService.importHasTagFromExcel(file, returnReceiptId);
            return ResponseUtils.success(result);
        } catch (ApplicationException e) {
            if (e.getErrorFile() != null) {
                // Log để debug
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                headers.setContentDispositionFormData("attachment", "error_file.xlsx");
                // Đảm bảo status code nhất quán (400 cho lỗi)
                return new ResponseEntity<>(e.getErrorFile(), headers, HttpStatus.BAD_REQUEST);
            }
            return ResponseUtils.error(13, e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return ResponseUtils.error(13, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Trả template file Excel theo loại thẻ")
    @GetMapping("/download-template")
    public ResponseEntity<Resource> downloadTemplateForCard(
            @RequestParam("hasTag") Boolean hasTag) {
        try {
            Resource resource = rrReturnReceiptDetailService.downloadTemplateCustom(hasTag);
            String fileName;
            if(hasTag){
                fileName = "template_tai_nhap_co_id_the.xlsx";
            } else {
                fileName = "template_tai_nhap_khong_co_id_the.xlsx";
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                    .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    @PostMapping("/get-details")
    public ResponseEntity<ResponseData<Page<ReturnReceiptDetailsDTO>>> getReturnReceiptDetails(
            @RequestBody ReturnReceiptDetailSearchRequest searchRequest) {
        int page = (searchRequest.getPage() != null) ? searchRequest.getPage() : 0;
        int size = (searchRequest.getSize() != null) ? searchRequest.getSize() : 10;
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id")
        );

        Page<ReturnReceiptDetailsDTO> result = rrReturnReceiptDetailService.getReturnReceiptDetails(searchRequest, pageable);
        return ResponseUtils.success(result);
    }
    @DeleteMapping("/{detailId}")
    @Operation(summary = "Xóa chi tiết phiếu tái nhập")
    public ResponseEntity<ResponseData<String>> deleteReturnReceiptDetail(
            @PathVariable("detailId") Integer detailId) {
        try {
            rrReturnReceiptDetailService.deleteReturnReceiptDetail(detailId);
            return ResponseUtils.success("Đã xóa chi tiết phiếu tái nhập thành công");
        } catch (ApplicationException e) {
            return ResponseUtils.error(13, e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return ResponseUtils.error(13, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/receipt/{returnReceiptId}")
    @Operation(summary = "Xóa tất cả chi tiết của phiếu tái nhập")
    public ResponseEntity<ResponseData<String>> deleteAllReturnReceiptDetails(
            @PathVariable("returnReceiptId") Integer returnReceiptId) {
        try {
            rrReturnReceiptDetailService.deleteAllReturnReceiptDetails(returnReceiptId);
            return ResponseUtils.success("Đã xóa tất cả chi tiết phiếu tái nhập thành công");
        } catch (ApplicationException e) {
            return ResponseUtils.error(13, e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return ResponseUtils.error(13, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @GetMapping("/check-tag-exist")
    @Operation(summary = "Kiểm tra ID thẻ có tồn tại trong disposal và status = 12")
    public ResponseEntity<ResponseData<Map<String, Object>>> checkTagExist(
            @RequestParam("tagId") String tagId) {
        Map<String, Object> result = rrReturnReceiptDetailService.checkTagExist(tagId);
        return ResponseUtils.success(result);
    }

    @GetMapping("/get-commodity-info-by-name")
    @Operation(summary = "Lấy thông tin hàng hóa từ tên (NameCardPortal)")
    public ResponseEntity<ResponseData<CommodityInfoDTO>> getCommodityInfoByName(
            @RequestParam("nameCardPortal") String nameCardPortal) {
        CommodityInfoDTO commodityInfo = rrReturnReceiptDetailService.getCommodityInfoByName(nameCardPortal);
        return ResponseUtils.success(commodityInfo);
    }

    @GetMapping("/get-latest-unit-price")
    @Operation(summary = "Lấy đơn giá mới nhất theo mã hàng hóa")
    public ResponseEntity<ResponseData<BigDecimal>> getLatestUnitPrice(
            @RequestParam("commodityCode") String commodityCode) {
        BigDecimal unitPrice = rrReturnReceiptDetailService.getLatestUnitPrice(commodityCode);
        return ResponseUtils.success(unitPrice);
    }

    @GetMapping("/get-contract-nos-by-name")
    @Operation(summary = "Lấy danh sách hợp đồng theo tên hàng hóa và mã kho")
    public ResponseEntity<ResponseData<List<ContractOrderDTO>>> getContractNosByNameCardPortal(
            @RequestParam("nameCardPortal") String nameCardPortal,
            @RequestParam("warehouseId") Integer warehouseId) {

        List<ContractOrderDTO> contracts = rrReturnReceiptDetailService.findContractNosByNameCardPortal(
                nameCardPortal,
                warehouseId);

        return ResponseUtils.success(contracts);
    }
    @GetMapping("/get-export-info")
    @Operation(summary = "Lấy thông tin số lượng đã xuất và đơn giá theo mã đơn hàng")
    public ResponseEntity<ResponseData<Map<String, Object>>> getExportInfo(
            @RequestParam("orderId") Integer orderId) {
        Map<String, Object> exportInfo = rrReturnReceiptDetailService.getExportInfo(orderId);
        return ResponseUtils.success(exportInfo);
    }

    @PostMapping("/export-accounting-request/{returnReceiptId}")
    @Operation(summary = "Xuất đề nghị hạch toán tái nhập ra Excel",
            description = "Xuất đề nghị hạch toán tái nhập theo mẫu kế toán")
    public ResponseEntity<byte[]> exportToExcelForAccountingRequest(
            @PathVariable Integer returnReceiptId,
            @RequestBody(required = false) AccountingRequest request) {
        try {
            // Nếu request null, tạo request mới với returnReceiptId
            if (request == null) {
                request = new AccountingRequest();
            }
            request.setReturnReceiptId(returnReceiptId);
            
            byte[] excelContent = rrReturnReceiptDetailService.exportToExcelForAccountingRequest(request);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Accounting_Request_For_Re_Import_" + returnReceiptId + ".xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel: " + e.getMessage());
        }
    }


    @PostMapping("/export-return-report/{returnReceiptId}")
    @Operation(summary = "Xuất báo cáo tái nhập ra Excel",
            description = "Xuất báo cáo tái nhập với tổng số lượng theo từng loại sản phẩm")
    public ResponseEntity<byte[]> exportToExcelForReturnReport(@PathVariable Integer returnReceiptId) {
        try {
            byte[] excelContent = rrReturnReceiptDetailService.exportToExcelForReturnReport(returnReceiptId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Return_Report_" + returnReceiptId + ".xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel báo cáo: " + e.getMessage());
        }
    }
    @PostMapping("/export-warehouse-report/{returnReceiptId}")
    @Operation(summary = "Xuất báo cáo tái nhập theo đơn vị ra Excel",
            description = "Xuất báo cáo tái nhập với thông tin chi tiết theo từng đơn vị và sản phẩm")
    public ResponseEntity<byte[]> exportToExcelForWarehouseReport(
            @PathVariable Integer returnReceiptId) {
        try {

            byte[] excelContent = rrReturnReceiptDetailService.exportToExcelForWarehouseReport(returnReceiptId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Warehouse_Return_Report_"+ returnReceiptId + ".xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel báo cáo: " + e.getMessage());
        }
    }
    @PostMapping("/export-fee-report/{returnReceiptId}")
    @Operation(summary = "Xuất báo cáo bảng kê hoàn phí theo đơn vị ra Excel",
            description = "Xuất báo cáo tái nhập với thông tin chi tiết theo từng đơn vị và sản phẩm")
    public ResponseEntity<byte[]> exportToExcelForFeeReport(
            @PathVariable Integer returnReceiptId,
            @RequestBody(required = false) FeeReportRequest request) {
        try {
            if (request == null) {
                request = new FeeReportRequest();
            }
            request.setReturnReceiptId(returnReceiptId);

            byte[] excelContent = rrReturnReceiptDetailService.exportToExcelForFeeReport(request);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Refund_Fee_Statement"+ returnReceiptId + ".xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel báo cáo: " + e.getMessage());
        }
    }
    //huydq - SSV - 12/05 - begin
    @PostMapping("/get-latest-unit-publication-price")
    @Operation(summary = "Lấy phí ấn phẩm mới nhất theo mã hàng hóa và nơi cá thể hóa")
    public ResponseEntity<ResponseData<BigDecimal>> getLatestUnitPublicationPrice(
            @RequestParam("commodityCode") String commodityCode,
            @RequestParam("printLocation") String printLocation) {
        BigDecimal unitPublicationPrice = rrReturnReceiptDetailService.getLatestUnitPublicationPrice(commodityCode, printLocation);
        return ResponseUtils.success(unitPublicationPrice);
    }

    @PostMapping("/get-latest-personalized-price")
    @Operation(summary = "Lấy phí cá thể hóa mới nhất theo mã hàng hóa")
    public ResponseEntity<ResponseData<BigDecimal>> getLatestPersonalizedPrice(
            @RequestParam("commodityCode") String commodityCode) {
        BigDecimal personalizedPrice = rrReturnReceiptDetailService.getLatestPersonalizedPrice(commodityCode);
        return ResponseUtils.success(personalizedPrice);
    }
    //huydq - SSV - 12/05 - end
    @PostMapping("/export-detail-to-excel/{returnReceiptId}")
    @Operation(summary = "Xuất chi tiet tai nhap ra Excel",
            description = "Xuất chi tiet tai nhap")
    public ResponseEntity<byte[]> exportDetailToExcel(
            @PathVariable Integer returnReceiptId) {
        try {

            byte[] excelContent = rrReturnReceiptDetailService.exportDetailToExcel(returnReceiptId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Refund_Fee_Statement"+ returnReceiptId + ".xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel báo cáo: " + e.getMessage());
        }
    }

    @GetMapping("/get-full-warehouse")
    @Operation(summary = "Lấy danh sách  AssigmentCode")
    public ResponseEntity<ResponseData<List<RrWarehouseDto>>> getWarehouseLst() {
        return ResponseUtils.success(rrReturnReceiptDetailService.getWarehouseLst());
    }
}


