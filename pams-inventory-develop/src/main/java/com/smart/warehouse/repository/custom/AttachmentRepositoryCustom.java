package com.smart.warehouse.repository.custom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.warehouse.model.dto.AttachmentDTO;

public interface AttachmentRepositoryCustom {
    Page<AttachmentDTO> findAttachments(Integer type, Integer refId, Pageable pageable);
}
