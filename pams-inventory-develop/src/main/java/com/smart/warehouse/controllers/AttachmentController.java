package com.smart.warehouse.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.constants.Role;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.BaseResponseFile;
import com.smart.client.utils.ResponseUtils;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.transfer.service.DcTransferOrderService;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.model.request.FileNameRequest;
import com.smart.warehouse.services.AttachmentService;
import com.smart.warehouse.services.TemplateService;

@RestController
@RequestMapping(Role.V1_ATTACHMENT)
@RequiredArgsConstructor
@Slf4j
public class AttachmentController {

    private final AttachmentService attachmentService;
    private final TemplateService templateService;
    private final DcTransferOrderService dcTransferOrderService;

    @PostMapping("/{id}/upload")
    @Operation(summary = "Upload tài liệu bổ sung")
    public ResponseEntity<ResponseData<AttachmentDTO>> uploadAttachment(
            @PathVariable("id") Long goodsReceiptNoteId,
            @RequestPart("file") MultipartFile file) {
        return ResponseUtils.success(
                attachmentService.uploadSupplementaryDocument(1, goodsReceiptNoteId, file)
        );
    }

    @PostMapping("/{id}")
    @Operation(summary = "Get danh sách tài liệu")
    public ResponseEntity<ResponseData<Page<AttachmentDTO>>> getAttachments(
            @PathVariable("id") Integer refId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtils.success(attachmentService.getAttachmentByRefId(1, refId, page, size));
    }

    @GetMapping("/{id}/templates/download")
    @Operation(summary = "Download biểu mẫu phiếu nhập kho")
    public ResponseEntity<Object> downloadTemplates(@PathVariable("id") Integer goodsReceiptNoteId) {
        try {
            log.info("Starting template download for GRN {}", goodsReceiptNoteId);
            Resource resource = templateService.generateTemplates(goodsReceiptNoteId);

            BaseResponseFile responseFile = new BaseResponseFile(
                    resource.getContentAsByteArray(),
                    "bieu_mau_nhap_kho.zip",
                    MediaType.APPLICATION_OCTET_STREAM_VALUE);

            return ResponseUtils.getResponseStreamingFile(responseFile);
        } catch (Exception e) {
            log.error("Error downloading templates for GRN {}: {}",
                    goodsReceiptNoteId, e.getMessage());
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{attachmentId}/delete")
    @Operation(summary = "Delete tài liệu")
    public ResponseEntity<ResponseData<Void>> deleteAttachment(
            @PathVariable("attachmentId") Long attachmentId) {
        attachmentService.deleteAttachment(attachmentId);
        return ResponseUtils.success();
    }

    @PostMapping("/{id}/upload-create")
    @Operation(summary = "Upload tài liệu bổ sung")
    public ResponseEntity<ResponseData<AttachmentDTO>> uploadFileAttachment(
            @PathVariable("id") Long transferOrderId,
            @RequestPart("file") MultipartFile file) {
        return ResponseUtils.success(
                attachmentService.uploadSupplementaryDocument(2, transferOrderId, file)
        );
    }

    @PostMapping("/{id}/transfer-create")
    @Operation(summary = "Get danh sách tài liệu")
    public ResponseEntity<ResponseData<Page<AttachmentDTO>>> getAttachmentsTransferCreate(
            @PathVariable("id") Integer refId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtils.success(attachmentService.getAttachmentByRefId(2, refId, page, size));
    }

    @PostMapping("/{id}/upload-file-for-re-import")
    @Operation(summary = "Upload tài liệu bổ sung")
    public ResponseEntity<ResponseData<AttachmentDTO>> uploadFileAttachmentForReImport(
            @PathVariable("id") Long returnReceiptId,
            @RequestPart("file") MultipartFile file) {
        return ResponseUtils.success(
                attachmentService.uploadSupplementaryDocument(4, returnReceiptId, file)
        );
    }

    @PostMapping("/{id}/get-file-for-re-import")
    @Operation(summary = "Get danh sách tài liệu")
    public ResponseEntity<ResponseData<Page<AttachmentDTO>>> getAttachmentsForReImport(
            @PathVariable("id") Integer refId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtils.success(attachmentService.getAttachmentByRefId(4, refId, page, size));
    }
    @PostMapping("/{id}/get-file-for-dc")
    @Operation(summary = "Get danh sách tài liệu")
    public ResponseEntity<ResponseData<Page<AttachmentDTO>>> getAttachmentsForDc(
            @PathVariable("id") Integer refId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtils.success(attachmentService.getAttachmentByRefId(3, refId, page, size));
    }

    @PostMapping("/get-file-for-dc-v2")
    @Operation(summary = "Get danh sách tài liệu")
    public ResponseEntity<ResponseData<Page<AttachmentDTO>>> getAttachmentsForDcV2(
            @RequestBody DcTransferOrderDTO.FileRequest rq) {
        return ResponseUtils.success(dcTransferOrderService.getListFileTransferOrder(rq));
    }

    @PostMapping("/common/download-attachment")
    public ResponseEntity<Object> downloadAttachment(
            @RequestParam Long attachmentId
    ) {
        BaseResponseFile responseFile = attachmentService.downloadAttachment(attachmentId);
        return ResponseUtils.getResponseStreamingFile(responseFile);
    }
    @PostMapping("/check-exist-file-name")
    public ResponseEntity<ResponseData<Boolean>> checkExistFileName(
            @RequestBody FileNameRequest request
    ) {
        return ResponseUtils.success(attachmentService.checkExistFileName(request));
    }
    @PostMapping("/{id}/upload-file-for-dc")
    @Operation(summary = "Upload tài liệu bổ sung")
    public ResponseEntity<ResponseData<AttachmentDTO>> uploadFileAttachmentForDC(
            @PathVariable("id") Long dcTransferOrderId,
            @RequestPart("file") MultipartFile file) {
        return ResponseUtils.success(
                attachmentService.uploadSupplementaryDocument(3, dcTransferOrderId, file)
        );
    }
    @PostMapping("/{id}/upload-file-for-ct")
    @Operation(summary = "Upload tài liệu bổ sung")
    public ResponseEntity<ResponseData<AttachmentDTO>> uploadFileAttachmentForCommodityTypeCategory(
            @PathVariable("id") Long commodityTypeCategoryId,
            @RequestPart("file") MultipartFile file) {
        return ResponseUtils.success(
                attachmentService.uploadSupplementaryDocument(5, commodityTypeCategoryId, file)
        );
    }
}
