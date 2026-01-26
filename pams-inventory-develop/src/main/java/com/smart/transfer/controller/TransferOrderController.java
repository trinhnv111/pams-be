package com.smart.transfer.controller;

import com.smart.client.utils.BaseResponseFile;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.dto.ImportHiCardDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.model.dto.ReportFilterDTO;
import com.smart.transfer.model.response.ITransferReportResponse;
import com.smart.transfer.service.InvTransferOrderService;
import com.smart.transfer.service.TemplateService;
import com.smart.transfer.service.TransferFilterService;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/transfer")
public class TransferOrderController {

    final InvTransferOrderService invTransferOrderService;
    final TransferFilterService transferFilterService;
    final TemplateService templateService;

    @GetMapping("/transferListSearch")
    @Operation(summary = "Tìm kiếm danh sách điều chuyển")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Page<InvTransferOrderDTO>>> search(InvTransferOrderDTO.Request request, Pageable pageable) {
        return ResponseUtils.success(invTransferOrderService.search(request, pageable));
    }

    @GetMapping("/find-by-id/{id}")
    @Operation(summary = "Lấy thông tin 1 bản ghi")
    public ResponseEntity<ResponseData<InvTransferOrderDTO>> findById(@PathVariable Integer id) {
        return ResponseUtils.success(invTransferOrderService.findById(id));
    }

    @GetMapping("/export-excel-suggestion")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<Object> exportExcel(InvTransferOrderDTO.Request request) throws IOException {
        byte[] excelContent = invTransferOrderService.exportExcelTransferSuggestion(request);
        return new ResponseEntity<>(excelContent, HttpStatus.OK);
    }

    @GetMapping("/print-item")
    @Operation(summary = "In bản ghi ở danh sách điều chuyển")
    public ResponseEntity<Object> exportWord(@RequestParam Integer id) {
        String fileName = "in.docx";
        byte[] fileBytes = templateService.exportDocTransferDetail(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")).body(fileBytes);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa bản ghi")
    public ResponseEntity<ResponseData<TransferTransferOrder>> delete(@PathVariable Long id) {
        return ResponseUtils.success(invTransferOrderService.delete(id));
    }

    @GetMapping("/filter")
    @Operation(summary = "Load data lên cbx để search nâng cao")
    public ResponseEntity<ResponseData<ReportFilterDTO>> getFilterExport() {
        return transferFilterService.getFilterExport();
    }

    @GetMapping("/download-zip")
    @Operation(summary = "Download file zip bản ghi danh sách tiếp nhận")
    public ResponseEntity<byte[]> downloadZip(@RequestParam Integer id) {
        try {
            Resource resource = templateService.generateZipReceptionListFile1(id);
            byte[] content = resource.getInputStream().readAllBytes();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDisposition(ContentDisposition.attachment().filename("bieu_mau_nhap_kho.zip").build());

            return ResponseEntity.ok().headers(headers).body(content);
        } catch (Exception e) {
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @GetMapping("/report")
    @Operation(summary = "Data report")
    public ResponseEntity<ResponseData<List<ITransferReportResponse>>> getReport(@RequestParam String fromDate, @RequestParam String toDate) {
        return ResponseUtils.success(invTransferOrderService.report(fromDate, toDate));
    }

    @GetMapping("/report-excel")
    @Operation(summary = "Xuất danh báo cáo")
    public ResponseEntity<Object> reportExcel(@RequestParam String fromDate, @RequestParam String toDate) {
        try {
            byte[] content = invTransferOrderService.reportTransfer(fromDate, toDate);

            BaseResponseFile responseFile = new BaseResponseFile(
                    content,
                    "bao_cao.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            return ResponseUtils.getResponseStreamingFile(responseFile);
        } catch (Exception e) {
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @GetMapping("/template-hi-card")
    @Operation(summary = "Xuất danh báo cáo")
    public ResponseEntity<Object> downloadTemplate(@RequestParam Integer id) {
        try {
            byte[] content = invTransferOrderService.downloadHiCardTemplate(id);

            BaseResponseFile responseFile = new BaseResponseFile(
                    content,
                    "template_import_hi_card.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            return ResponseUtils.getResponseStreamingFile(responseFile);
        } catch (Exception e) {
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }


    @PostMapping("/import-hi-card")
    public ResponseEntity<ResponseData<ImportHiCardDTO.ImportHiCardDTOResult>> importHiCardFile(
            @RequestParam("file") MultipartFile file) {
        try {
            // Gọi service để xử lý file
            ImportHiCardDTO.ImportHiCardDTOResult responses = invTransferOrderService.importFileExcelHiCard(file);

            // Trả về kết quả thành công
            return ResponseUtils.success(responses);
        } catch (ApplicationException ex) {
            // Trả về lỗi chung nếu xảy ra vấn đề khác
            return ResponseUtils.error(400, ex.getMessage(), HttpStatus.BAD_REQUEST);

        }
    }
}
