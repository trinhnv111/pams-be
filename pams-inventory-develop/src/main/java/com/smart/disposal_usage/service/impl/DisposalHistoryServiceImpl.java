package com.smart.disposal_usage.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.smart.disposal_usage.model.dto.DisposalHistoryDTO;
import com.smart.disposal_usage.model.entity.DisposalHistory;
import com.smart.disposal_usage.repository.DisposalHistoryRepository;
import com.smart.disposal_usage.service.DisposalHistoryService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DisposalHistoryServiceImpl implements DisposalHistoryService {

    private final DisposalHistoryRepository disposalHistoryRepository;

    @Override
    public Page<DisposalHistoryDTO> getListHistory(String code, Pageable pageable) {
        Page<DisposalHistory> findAll = disposalHistoryRepository.findAllHistory(code, pageable);
        List<DisposalHistoryDTO> results = findAll.stream()
                .map(DisposalHistoryDTO::new)
                .collect(Collectors.toList());

        return new PageImpl<>(results, pageable, findAll.getTotalElements());
    }
}
