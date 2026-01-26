package com.smart.disposal_usage.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.disposal_usage.model.dto.DisposalHistoryDTO;

public interface DisposalHistoryService {
    Page<DisposalHistoryDTO> getListHistory(String code, Pageable pageable);
}
