package com.smart.warehouse.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.smart.warehouse.entity.WhHistory;
import com.smart.warehouse.model.dto.HistoryDTO;
import com.smart.warehouse.repository.HistoryRepository;
import com.smart.warehouse.services.HistoryService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class HistoryServiceImpl implements HistoryService {

    private final HistoryRepository historyRepository;

    @Override
    public Page<HistoryDTO> getListHistory(Integer id, Pageable pageable) {
        Page<WhHistory> findAll = historyRepository.findAllHistory(id, pageable);
        List<HistoryDTO> results = findAll.stream()
                .map(HistoryDTO::new)
                .collect(Collectors.toList());

        return new PageImpl<>(results, pageable, findAll.getTotalElements());
    }
}

