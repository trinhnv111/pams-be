package com.smart.disposal_usage.controller;

import com.smart.client.utils.BaseResponseFile;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.dto.DisposalAttachmentDTO;
import com.smart.disposal_usage.service.DisposalAttachmentService;


@RequestMapping("/v1.0/attachment")
@RestController
@RequiredArgsConstructor
public class DisposalAttachmentController {

    private final DisposalAttachmentService disposalAttachmentService;

    @GetMapping("/get-list-attachments")
    public ResponseEntity<ResponseData<Page<DisposalAttachmentDTO>>> getListAttachments(
            @RequestParam String code,
            @RequestParam Integer page,
            @RequestParam Integer size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDTG"));
        return ResponseUtils.success(disposalAttachmentService.getListAttachment(code, pageable));
    }

    @DeleteMapping("/detete-attachments")
    public ResponseEntity<ResponseData<Page<DisposalAttachmentDTO>>> deleteAttachments(
            @RequestParam Long attachmentId
    ) {
        disposalAttachmentService.deleteAttachment(attachmentId);
        return ResponseUtils.success();
    }

    @PostMapping("/download-attachment")
    public ResponseEntity<Object> downloadAttachment(
            @RequestParam Long attachmentId
    ) {
        BaseResponseFile responseFile = disposalAttachmentService.downloadAttachment(attachmentId);
        return ResponseUtils.getResponseStreamingFile(responseFile);
    }

    @GetMapping("/get-attachment-log-error")
    public ResponseEntity<ResponseData<DisposalAttachmentDTO>> getAttachmentLogError(
            @RequestParam String code
    ) {
        return ResponseUtils.success(disposalAttachmentService.getAttachmentLogError(code));
    }

}
