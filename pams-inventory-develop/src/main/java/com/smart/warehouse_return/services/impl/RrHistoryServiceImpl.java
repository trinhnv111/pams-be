package com.smart.warehouse_return.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.smart.client.exceptions.ApplicationException;
import com.smart.warehouse_return.entity.RrHistory;
import com.smart.warehouse_return.entity.RrReturnReceipt;
import com.smart.warehouse_return.model.dto.RrHistoryDTO;
import com.smart.warehouse_return.repository.RrHistoryRepository;
import com.smart.warehouse_return.repository.RrReturnReceiptRepository;
import com.smart.warehouse_return.services.RrHistoryService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RrHistoryServiceImpl implements RrHistoryService {

    private final RrHistoryRepository historyRepository;
    private final RrReturnReceiptRepository rrReturnReceiptRepository;


    //huydq - SSV - 22/04 - begin
    //BUG-C0425-0242
    @Override
    public Page<RrHistoryDTO> getListHistory(Long id, Pageable pageable) {
        Optional<RrReturnReceipt> returnReceipt = rrReturnReceiptRepository.
                findByIdAndDeleted(Math.toIntExact(id),0);
        if(returnReceipt.isEmpty()){
            throw new ApplicationException("Không tìm thấy phiếu tái nhập");
        }
        Page<RrHistory> findAll = historyRepository.findAllHistory(id, pageable);
        List<RrHistoryDTO> results = findAll.stream()
                .map(RrHistoryDTO::new)
                .collect(Collectors.toList());

        return new PageImpl<>(results, pageable, findAll.getTotalElements());
    }
    //huydq - SSV - 22/04 - end



}
