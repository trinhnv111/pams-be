package com.smart.transfer.service.impl;

import com.smart.transfer.service.DCTransferBackgroundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class DCTransferAsyncExecutor {

    private final DCTransferBackgroundService transactionService;

    public DCTransferAsyncExecutor(DCTransferBackgroundService transactionService) {
        this.transactionService = transactionService;
    }

    @Async
    public CompletableFuture<Void> runAsync(Integer refId, String token, String resourceCode, String resourceId,
                                            String clientMessageId, String currentUser, Integer status) {
        log.info("DCTransferBackgroundServiceImpl : Chạy luồng ngầm DCTransferAsyncExecutor ID lệnh Đề nghị: " + refId
        +" với STATUS " + status);
        transactionService.createDCTransferBackgroundFullTransactionRun(refId, token,
                resourceCode, resourceId, clientMessageId, currentUser, status);
        return CompletableFuture.completedFuture(null);
    }
}
