package com.smart.disposal_usage.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.disposal_usage.model.entity.DisposalTransferOrdersEntity;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.transfer.model.dto.DcTransferOrderDTO;

import java.util.List;

public interface DisposalTransferOrdersService {
    Page<DisposalTransferOrdersEntity> getListTransfer(String codeTransfer, Pageable pageable);

    DisposalWhDisposalUsageOrders getTransferExportUsing(List<Integer> transferOrderId );

    Page<DcTransferOrderDTO> getAllDcTransferOrder(DcTransferOrderDTO.Request request);

}
