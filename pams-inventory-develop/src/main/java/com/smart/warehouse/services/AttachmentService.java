package com.smart.warehouse.services;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.utils.BaseResponseFile;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.model.request.FileNameRequest;

public interface AttachmentService {
    Page<AttachmentDTO> getAttachmentByRefId(Integer type, Integer refId, Integer page, Integer size);

    AttachmentDTO saveAttachment(Integer type, AttachmentRequest request);
    void deleteAttachment(Long attachmentId);

    AttachmentDTO uploadSupplementaryDocument(Integer type, Long refId, MultipartFile file);
    BaseResponseFile downloadAttachment(Long admAttachmentId);

    Boolean checkExistFileName(FileNameRequest request);

}
