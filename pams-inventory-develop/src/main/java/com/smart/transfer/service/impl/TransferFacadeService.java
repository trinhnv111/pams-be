package com.smart.transfer.service.impl;

import com.smart.client.utils.Utils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
@Slf4j
public class TransferFacadeService {

    private final TransferAsyncExecutor asyncExecutor;

    public TransferFacadeService(TransferAsyncExecutor asyncExecutor) {
        this.asyncExecutor = asyncExecutor;
    }

    public void startImportNormalCard(byte[] file, Integer transferOrderId,String currentUser, String fileName,
                                      String token , String resourceCode, String resourceId,
                                      String clientMessageId) {
        // validate nhanh
        log.info("TransferAsyncExecutor : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                +" với STATUS " + transferOrderId);
        Utils.logMemory("TransferAsyncExecutor.startImportNormalCard()",clientMessageId);
        // log audit
        asyncExecutor.runAsyncImportNormalCard(file, transferOrderId, currentUser, fileName, token, resourceCode, resourceId, clientMessageId);
    }

}
