package com.smart.warehouse_return.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.warehouse_return.model.dto.RrHistoryDTO;

public interface RrHistoryService {
    Page<RrHistoryDTO> getListHistory(Long id, Pageable pageable);
}
