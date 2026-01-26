package com.smart.transfer.controller;

import com.smart.transfer.utils.ExcelUtils;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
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
import com.smart.constants.Role;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.request.FindTE66Request;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.response.WhCommodityTypeCategoryProjection;
import com.smart.transfer.service.TransferRequestService;
import com.smart.warehouse.model.dto.AttachmentDTO;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping(Role.V1_TRANSFER_REQUEST)
public class TransferRequestController {
    final TransferRequestService transferRequestService;
    private final ExcelUtils excelUtils;
    //bo
//    @PostMapping(value = "/save-complete-request", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    @Operation(summary = "Lưu/Cập nhật toàn bộ thông tin phiếu điều chuyển")
//    public ResponseEntity<ResponseData<TransferOrderDTO>> saveCompleteTransferRequest(
//            @RequestPart("transferOrder") String transferOrderJson,
//            @RequestPart("details") String detailsJson,
//            @RequestPart(value = "file", required = false) MultipartFile file) {
//
//        try {
//            ObjectMapper mapper = new ObjectMapper();
//            mapper.registerModule(new JavaTimeModule());
//
//            TransferOrderDTO transferOrder = mapper.readValue(transferOrderJson, TransferOrderDTO.class);
//            List<NormalCardImportDTO> details = mapper.readValue(detailsJson,
//                    new TypeReference<List<NormalCardImportDTO>>() {});
//
//            TransferRequestCompleteDTO completeDTO = TransferRequestCompleteDTO.builder()
//                    .transferOrder(transferOrder)
//                    .details(details)
//                    .attachmentFile(file)
//                    .build();
//
//            return ResponseUtils.success(
//                    transferRequestService.saveCompleteTransferRequest(completeDTO)
//            );
//        } catch (JsonProcessingException e) {
//            throw new ApplicationException("Invalid JSON format: " + e.getMessage());
//        }
//    }

    @PostMapping("/create-or-update")
    @Operation(summary = "Lưu thông tin chung")
    public ResponseEntity<ResponseData<TransferOrderDTO>> createOrUpdateTransferOrder(@RequestBody @Valid TransferOrderDTO transferOrderDTO) {
        TransferOrderDTO transferOrderResponse = transferRequestService.createOrUpdateTransferOrder(transferOrderDTO);
        return ResponseUtils.success(transferOrderResponse);
    }


    @PostMapping("/save-transfer-request-details/manual/{transferOrderId}")
    @Operation(summary = "Lưu chi tiết phiếu điều chuyển nhập tay")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<List<NormalCardImportDTO>>> saveManualTransferRequest(
            @PathVariable("transferOrderId") Integer transferOrderId,
            @RequestBody List<NormalCardImportDTO> dtos) {
        List<NormalCardImportDTO> result = transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        return ResponseUtils.success(result);
    }
    @PostMapping("/upload-file-attachment/{id}")
    @Operation(summary = "Upload tài liệu bổ sung")
    public ResponseEntity<ResponseData<AttachmentDTO>> uploadFileAttachment(
            @PathVariable("id") Long transferOrderId,
            @RequestPart("file") MultipartFile file) {
        return ResponseUtils.success(
                transferRequestService.uploadSupplementaryDocument(transferOrderId, file)
        );
    }
    //huydq - SSV - 25/04 - fix theo logic pentest - begin
    @PostMapping("/update-order-saveDraft")
    public ResponseEntity<ResponseData<String>> updateOrderSaveDraft(
            @RequestParam Integer transferOrderId,
            @RequestParam Integer saveDraft) {
        transferRequestService.updateOrderSaveDraft(transferOrderId, saveDraft);
        return ResponseUtils.success("Updated successfully");
    }
    //huydq - SSV - 25/04 - fix theo logic pentest - end

    @DeleteMapping("/delete-transfer-detail/{detailId}")
    @Operation(summary = "Xóa chi tiết phiếu điều chuyển")
    public ResponseEntity<ResponseData<String>> deleteTransferDetail(
            @PathVariable Integer detailId) {
        transferRequestService.deleteTransferDetail(detailId);
        return ResponseUtils.success("Deleted successfully");
    }
    @PostMapping("/get-transfer-details")
    public ResponseEntity<ResponseData<Page<NormalCardImportDTO>>> getTransferDetails(
            @RequestBody TransferDetailSearchRequest searchRequest) {
        int page = (searchRequest.getPage() != null) ? searchRequest.getPage() : 0;
        int size = (searchRequest.getSize() != null) ? searchRequest.getSize() : 10;
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "transferDetailsId")
        );

        Page<NormalCardImportDTO> result = transferRequestService.getDetails(searchRequest, pageable);
        return ResponseUtils.success(result);
    }
    @PostMapping("/get-transfer-hi-details")
    @Operation(summary = "Lấy danh sách chi tiết phiếu điều chuyển cho Thẻ Hi")
    public ResponseEntity<ResponseData<Page<HiCardImportDTO>>> getTransferHiDetails(
            @RequestBody TransferDetailSearchRequest searchRequest) {
        int page = (searchRequest.getPage() != null) ? searchRequest.getPage() : 0;
        int size = (searchRequest.getSize() != null) ? searchRequest.getSize() : 10;
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "transferDetailsId")
        );

        Page<HiCardImportDTO> result = transferRequestService.getHiDetails(searchRequest, pageable);
        return ResponseUtils.success(result);
    }

    @GetMapping("/get-blank-type-TE66")
    @Operation(summary = "Lấy danh sách  BlankTypeTE66")
    public ResponseEntity<ResponseData<List<String>>> getBlankTypeTE66() {
        List<String> details = transferRequestService.findAllByDistinctBlankTypeTE66();
        return ResponseUtils.success(details);
    }
    @GetMapping("/get-product-type-TE66")
    @Operation(summary = "Lấy danh sách  ProductTypeTE66")
    public ResponseEntity<ResponseData<List<String>>> getProductTypeTE66() {
        List<String> details = transferRequestService.findAllByDistinctProductTypeTE66();
        return ResponseUtils.success(details);
    }
    @GetMapping("/get-card-blank-TE66")
    @Operation(summary = "Lấy danh sách  CardBlankTE66")
    public ResponseEntity<ResponseData<List<String>>> getCardBlankTE66() {
        List<String> details = transferRequestService.findAllByDistinctCardBlankTE66();
        return ResponseUtils.success(details);
    }
    @GetMapping("/get-card-rank-TE66")
    @Operation(summary = "Lấy danh sách  CardRankTE66")
    public ResponseEntity<ResponseData<List<String>>> getCardRankTE66() {
        List<String> details = transferRequestService.findAllByDistinctCardRankTE66();
        return ResponseUtils.success(details);
    }
    @GetMapping("/get-name-card-portal")
    @Operation(summary = "Lấy danh sách  NameCardPortal")
    public ResponseEntity<ResponseData<List<String>>> getNameCardPortal() {
        List<String> details = transferRequestService.findAllByDistinctNameCardPortal();
        return ResponseUtils.success(details);
    }
    @GetMapping("/get-gl-code")
    @Operation(summary = "Lấy danh sách  GlCode")
    public ResponseEntity<ResponseData<List<String>>> getGlCode() {
        List<String> details = transferRequestService.findAllByDistinctGlCode();
        return ResponseUtils.success(details);
    }
    @GetMapping("/get-name")
    @Operation(summary = "Lấy danh sách  Name")
    public ResponseEntity<ResponseData<List<String>>> getName() {
        List<String> details = transferRequestService.findAllByDistinctName();
        return ResponseUtils.success(details);
    }
    // Thêm endpoint cho thẻ Hi - Lưu thủ công
    @PostMapping("/save-transfer-request-details-hi/manual/{transferOrderId}")
    @Operation(summary = "Lưu chi tiết phiếu điều chuyển thẻ Hi nhập tay")
    public ResponseEntity<ResponseData<List<HiCardImportDTO>>> saveManualHiCardRequest(
            @PathVariable("transferOrderId") Integer transferOrderId,
            @RequestBody List<HiCardImportDTO> dtos) {
        List<HiCardImportDTO> result = transferRequestService.saveManualHiCardRequest(dtos, transferOrderId);
        return ResponseUtils.success(result);
    }

    @PostMapping(value = "/save-transfer-request-details/import/{transferOrderId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Lưu chi tiết phiếu điều chuyển từ file excel")
    public ResponseEntity<?> importNormalCard(
            @PathVariable("transferOrderId") Integer transferOrderId,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        try {
            ImportResultWithFile resultWithFile = transferRequestService.importNormalCard(file, transferOrderId, request);
            ImportResponseDTO responseDTO = new ImportResponseDTO();

            // Nếu có file lỗi, trả về file lỗi
            if (resultWithFile.getErrorFile() != null) {
                return ResponseEntity
                        .ok()
                        .header("Content-Disposition", "attachment; filename=error_file.xlsx")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(resultWithFile.getErrorFile());
            }

            // Nếu không có lỗi, trả về responseDTO
            responseDTO.setSuccess(true);
            responseDTO.setMessage(resultWithFile.getResultMessage());
            responseDTO.setOrder(resultWithFile.getOrder());
            return ResponseUtils.success(responseDTO);
        } catch (Exception e) {
            return ResponseUtils.error(13, "Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(value = "/save-transfer-request-details-hi/import/{transferOrderId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Lưu chi tiết phiếu điều chuyển thẻ Hi từ file Excel")
    public ResponseEntity<?> importHiCardFromFile(
            @PathVariable("transferOrderId") Integer transferOrderId,
            @RequestParam("file") MultipartFile file) {
        try {
            ImportResultWithFile result = transferRequestService.importHiCardFromFile(file, transferOrderId);
            if (result.getErrorFile() != null) {
                return ResponseEntity
                        .ok()
                        .header("Content-Disposition", "attachment; filename=error_file.xlsx")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(result.getErrorFile());
            }

            ImportResponseDTO responseDTO = new ImportResponseDTO();
            responseDTO.setSuccess(result.getRowErrors().isEmpty());
            responseDTO.setMessage(result.getResultMessage());
            responseDTO.setErrors(result.getRowErrors().entrySet().stream()
                    .flatMap(entry -> entry.getValue().stream()
                            .map(error -> String.format("Dòng %d: %s", entry.getKey(), error)))
                    .collect(Collectors.toList()));
            return ResponseUtils.success(responseDTO);
        } catch (ApplicationException e) {
            return ResponseUtils.error(13, "Lỗi: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return ResponseUtils.error(13, "Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping("/save-transfer-request-details-smb/manual/{transferOrderId}")
    @Operation(summary = "Lưu chi tiết phiếu điều chuyển thẻ SMB nhập tay")
    public ResponseEntity<ResponseData<List<SmbCardImportDTO>>> saveManualSmbCardRequest(
            @PathVariable("transferOrderId") Integer transferOrderId,
            @RequestBody List<SmbCardImportDTO> dtos) {
        List<SmbCardImportDTO> result = transferRequestService.saveManualSmbCardRequest(dtos, transferOrderId);
        return ResponseUtils.success(result);
    }

    // Thêm endpoint cho Thẻ SMB - Import từ file
    //huydq_16_04_25_fix_bug
    @PostMapping(value = "/save-transfer-request-details-smb/import/{transferOrderId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Lưu chi tiết phiếu điều chuyển thẻ SMB từ file Excel")
    public ResponseEntity<?> importSmbCardFromFile(
            @PathVariable("transferOrderId") Integer transferOrderId,
            @RequestParam("file") MultipartFile file) {
        try {
            ImportResultWithFile result = transferRequestService.importSmbCardFromFile(file, transferOrderId);
            if (result.getErrorFile() != null) {
                return ResponseEntity
                        .ok()
                        .header("Content-Disposition", "attachment; filename=error_file_smb.xlsx")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(result.getErrorFile());
            }

            ImportResponseDTO responseDTO = new ImportResponseDTO();
            responseDTO.setSuccess(result.getRowErrors().isEmpty());
            responseDTO.setMessage(result.getResultMessage());
            responseDTO.setErrors(result.getRowErrors().entrySet().stream()
                    .flatMap(entry -> entry.getValue().stream()
                            .map(error -> String.format("Dòng %d: %s", entry.getKey(), error)))
                    .collect(Collectors.toList()));
            return ResponseUtils.success(responseDTO);
        } catch (ApplicationException e) {
            return ResponseUtils.error(13, "Lỗi: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return ResponseUtils.error(13, "Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    //huydq_16_04_25_fix_bug

    // Thêm endpoint để lấy chi tiết cho Thẻ SMB
    @PostMapping("/get-transfer-smb-details")
    @Operation(summary = "Lấy danh sách chi tiết phiếu điều chuyển cho Thẻ SMB")
    public ResponseEntity<ResponseData<Page<SmbCardImportDTO>>> getTransferSmbDetails(
            @RequestBody TransferDetailSearchRequest searchRequest) {
        int page = (searchRequest.getPage() != null) ? searchRequest.getPage() : 0;
        int size = (searchRequest.getSize() != null) ? searchRequest.getSize() : 10;
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "transferDetailsId")
        );

        Page<SmbCardImportDTO> result = transferRequestService.getSmbDetails(searchRequest, pageable);
        return ResponseUtils.success(result);
    }
    // Cập nhật endpoint để tải template, phân biệt theo loại thẻ
    @Operation(summary = "Trả template file Excel theo loại thẻ")
    @GetMapping("/download-template")
    public ResponseEntity<Resource> downloadTemplateForCard(
            @RequestParam("type") String type) { // type có thể là "normal", "hi", hoặc "smb"
        try {
            Resource result;
            String fileName;
            if ("normal".equalsIgnoreCase(type)) {
                Resource resourceTheThuong = new ClassPathResource("template/import/import_the_thuong_dieu_chuyen.xlsx");
                result =  excelUtils.generateDataTheThuongDNDC(resourceTheThuong);
                fileName = "template_the_thuong_dieu_chuyen.xlsx";
            } else if ("hi".equalsIgnoreCase(type)) {
                Resource resourceTheHi = new ClassPathResource("template/import/import_the_hi_dieu_chuyen.xlsx");
                result =  excelUtils.generateDataTheHiDNDC(resourceTheHi);
                fileName = "template_the_hi_dieu_chuyen.xlsx";
            } else if ("smb".equalsIgnoreCase(type)) {
                Resource resourceTheSmb = new ClassPathResource("template/import/import_the_smb_dieu_chuyen.xlsx");
                result =  excelUtils.generateDataTheSMBDNDC(resourceTheSmb);
                fileName = "template_the_smb_dieu_chuyen.xlsx";
            } else {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                    .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    @PostMapping("/delete-all-details/{transferOrderId}")
    @Operation(summary = "Xóa toàn bộ chi tiết của phiếu điều chuyển")
    public ResponseEntity<ResponseData<String>> deleteAllTransferDetails(
            @PathVariable Integer transferOrderId) {
        transferRequestService.deleteAllDetailsForTransferOrder(transferOrderId);
        return ResponseUtils.success("Xóa toàn bộ chi tiết thành công");
    }
    @PostMapping("/get-all-card-ranks-for-hi")
    @Operation(summary = "Lấy toàn bộ danh sách cặp Loại phôi thẻ và Hạng thẻ cho Thẻ Hi")
    public ResponseEntity<ResponseData<Map<String, List<String>>>> getAllCardRanksForHi() {
        Map<String, List<String>> cardRanksByBlankType = transferRequestService.getAllCardRanksForHi();
        return ResponseUtils.success(cardRanksByBlankType);
    }
    @GetMapping("/find-by-name")
    public ResponseEntity<ResponseData<TransferCommodityTypeCategoryDTO>> findCommodityTypeByName(@RequestParam String name) {
        TransferCommodityTypeCategoryDTO category = transferRequestService.findCommodityTypeByName(name);
        return ResponseUtils.success(category);
    }
    @PostMapping("/update-transfer-status")
    public ResponseEntity<ResponseData<String>> updateTransferStatus(
            @RequestParam Integer transferDetailId,
            @RequestParam boolean transfer) {
        String response = transferRequestService.updateTransferStatus(transferDetailId, transfer);
        return ResponseUtils.success(response);
    }
    @PostMapping("/export-transfer-details-to-word/{transferOrderId}")
    public ResponseEntity<byte[]> exportTransferDetailsToWord(@PathVariable("transferOrderId") Integer transferOrderId
    ) throws IOException {
        byte[] wordBytes = transferRequestService.exportTransferDetailsToWord(transferOrderId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=export_smb_" + transferOrderId + ".pdf")
                .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                .body(wordBytes);
    }

    @PostMapping("/export-transfer-details-to-excel/{transferOrderId}")
    @Operation(summary = "Xuất dữ liệu phôi thẻ ra Excel",
            description = "Xuất dữ liệu phôi thẻ theo mẫu 'Đề nghị xuất phôi trình ký'")
    public ResponseEntity<byte[]> exportCardBlanksToExcel(@PathVariable Integer transferOrderId) {
        try {
            byte[] excelContent = transferRequestService.exportTransferDetailsToExcel(transferOrderId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/pdf"));
            headers.setContentDispositionFormData("attachment", "De_nghi_xuat_phoi_" + transferOrderId + ".pdf");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (IOException e) {
            throw new ApplicationException("Lỗi khi xuất Excel: " + e.getMessage());
        }
    }
    @GetMapping("/find-transfer-base-by-common-type")
    public ResponseEntity<ResponseData<List<TransferBaseDTO>>> findAllTransferBaseByCommonType(@RequestParam String commonType) {
        List<TransferBaseDTO> transferBaseDTO = transferRequestService.findAllTransferBaseByCommonType(commonType);
        return ResponseUtils.success(transferBaseDTO);
    }
    @PostMapping("/get-name-card-portal-by-TE66")
    public ResponseEntity<ResponseData<WhCommodityTypeCategoryProjection>> getTransferSmbDetails(
            @RequestBody FindTE66Request searchRequest) {
        WhCommodityTypeCategoryProjection result = transferRequestService.findByTE66(searchRequest);
        return ResponseUtils.success(result);
    }
    //huydq - SSV - 12/05 - begin
    @GetMapping("/find-all-print-location/{commodityCode}")
    public ResponseEntity<ResponseData<List<String>>> findAllPrintLocation(
            @PathVariable String commodityCode) {
        List<String> result = transferRequestService.findAllPrintLocation(commodityCode);
        return ResponseUtils.success(result);
    }
    @GetMapping("/find-code-by-name-card-portal/{nameCardPortal}")
    public ResponseEntity<ResponseData<String>> findCommodityCodeByNameCardPortal(
            @PathVariable String nameCardPortal) {
        String result = transferRequestService.findCommodityCodeByNameCardPortal(nameCardPortal);
        return ResponseUtils.success(result);
    }
    //huydq - SSV - 12/05 - end
    @GetMapping("/export-card-details-to-excel")
    public ResponseEntity<byte[]> exportCardDetail(
            @RequestParam("transferOrderId") Integer transferOrderId,
            @RequestParam(value = "isView", defaultValue = "false") boolean isView
    ) throws IOException {
        byte[] excelBytes = transferRequestService.exportCardDetail(transferOrderId, isView);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=chi_tiet_de_nghi_" + transferOrderId + ".xlsx")
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(excelBytes);
    }
    @PostMapping("/export-transfer-details-to-test/{transferOrderId}")
    public ResponseEntity<byte[]> exportTransferDetailsToWordTest(@PathVariable("transferOrderId") Integer transferOrderId
    ) throws IOException {
        byte[] wordBytes = transferRequestService.exportCardTest(transferOrderId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=export_smb_" + transferOrderId + ".pdf")
                .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                .body(wordBytes);
    }

    @GetMapping("/export-excel")
    public void exportExcel(@RequestParam String transferOrderCode,HttpServletResponse response) throws Exception {
        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=transfer_orders.xlsx"
        );
        transferRequestService.exportLogCardImportExcelTransferOrder(transferOrderCode,response);
    }

}

