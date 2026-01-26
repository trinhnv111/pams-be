package com.smart.transfer.service;

import com.smart.transfer.model.request.TransferSaveRequest;

public interface ReceivingTransfersService {
    void saveReceivingTransfers(TransferSaveRequest request);
    void saveTransferInventoryContract(Integer transferOrderId);

}
