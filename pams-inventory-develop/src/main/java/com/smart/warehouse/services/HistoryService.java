package com.smart.warehouse.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.warehouse.model.dto.HistoryDTO;


public interface HistoryService {
    Page<HistoryDTO> getListHistory(Integer id, Pageable pageable);
}


