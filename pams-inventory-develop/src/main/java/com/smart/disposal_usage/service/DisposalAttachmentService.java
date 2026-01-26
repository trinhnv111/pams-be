package com.smart.disposal_usage.service;

import com.smart.client.utils.BaseResponseFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.disposal_usage.model.dto.DisposalAttachmentDTO;
import com.smart.disposal_usage.model.entity.DisposalWhAttachmentEntity;

public interface DisposalAttachmentService {

    void deleteAttachment(Long attachmentId);

    Page<DisposalAttachmentDTO> getListAttachment(String code, Pageable pageable);

    DisposalWhAttachmentEntity create(DisposalWhAttachmentEntity disposalAttachment);

    BaseResponseFile downloadAttachment(Long admAttachmentId);

    DisposalAttachmentDTO getAttachmentLogError(String code);

}
