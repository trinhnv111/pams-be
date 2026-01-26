package com.smart.transfer.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.transfer.model.dto.ReportFilterDTO;
import com.smart.transfer.repository.DcTransferOrderRepository;
import com.smart.transfer.repository.TransferCommonRepository;
import com.smart.transfer.repository.TransferTransferOrderRepository;

import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TransferFilterService {

    final TransferCommonRepository invCommonRepository;
    final TransferTransferOrderRepository invTransferOrderRepository;
    final DcTransferOrderRepository dcTransferOrderRepository;

    public ResponseEntity<ResponseData<ReportFilterDTO>> getFilterExport() {
        return ResponseUtils.success(
                ReportFilterDTO.builder()
                        .typeInputForm(
                                invCommonRepository.findAllByCommonType("CM002")
                                        .stream()
                                        .filter(Objects::nonNull)
                                        .collect(Collectors.toList())
                        )
                        .listTransferType(
                                invCommonRepository.findAllByCommonType("CM001")
                                        .stream()
                                        .filter(Objects::nonNull)
                                        .collect(Collectors.toList())
                        )
                        .listCreatedFullName(
                                invTransferOrderRepository.findCreatedFullName()
                                        .stream()
                                        .filter(Objects::nonNull)
                                        .collect(Collectors.toList())
                        )
                        .listCreatedBy(
                                dcTransferOrderRepository.findCreatedFullName()
                                        .stream()
                                        .filter(Objects::nonNull)
                                        .collect(Collectors.toList())
                        )
                        .listFromWarehouse(
                                invTransferOrderRepository.findFromWarehouseName()
                                        .stream()
                                        .filter(Objects::nonNull)
                                        .collect(Collectors.toList())
                        )
                        .build()
        );
    }

}
