package com.smart.transfer.service.impl;

import com.smart.client.utils.Utils;
import com.smart.transfer.service.TransferBackgroundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class TransferAsyncExecutor {

    private final TransferBackgroundService transferBackgroundService;

    public TransferAsyncExecutor(TransferBackgroundService transferBackgroundService) {
        this.transferBackgroundService = transferBackgroundService;
    }

    @Async
    public CompletableFuture<Void> runAsyncImportNormalCard(byte[] file, Integer transferOrderId,String currentUser, String fileName,
                                                            String token , String resourceCode, String resourceId,
                                                            String clientMessageId) {
        log.info("TransferAsyncExecutor : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId);
        Utils.logMemory("TransferAsyncExecutor.runAsyncImportNormalCard()",clientMessageId);
        transferBackgroundService.importNormalCard(file, transferOrderId, currentUser, fileName, token, resourceCode, resourceId, clientMessageId);
        return CompletableFuture.completedFuture(null);
    }

}
