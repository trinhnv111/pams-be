package com.smart.disposal_usage.service.impl;

import com.smart.disposal_usage.service.DisposalUsageBackGroundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class DisposalUsageAsyncExecutor {
    private final DisposalUsageBackGroundService disposalUsageBackGroundService;

    public DisposalUsageAsyncExecutor (DisposalUsageBackGroundService disposalUsageBackGroundService) {
        this.disposalUsageBackGroundService = disposalUsageBackGroundService;
    }

    @Async
    public CompletableFuture<Void> runAsyncReadingFileExportUsing(String importType, byte[] file, String currentCode,
                                                            String currentUser, String fileName,
                                                            String token , String resourceCode, String resourceId,
                                                            String clientMessageId) {
        log.info("DisposalUsageAsyncExecutor : Chạy Import file ngầm với Mã lệnh Xuất dùng: " + currentCode);
        disposalUsageBackGroundService.readingFileExportUsing(importType, file, currentCode, currentUser,
                fileName, token, resourceCode, resourceId, clientMessageId);
        return CompletableFuture.completedFuture(null);
    }

    @Async
    public CompletableFuture<Void> updaterDisposalDisposalUsageStatus(Long refId, String code,
                                                   String currentUser, String token , String resourceCode,
                                                   String resourceId, String clientMessageId) {
        log.info("DisposalUsageAsyncExecutor : Xử lý MO luồng xuất dùng mã đề nghị " + code
                + " Bắt đầu TỪ CHỐI lệnh bị từ chối");
        disposalUsageBackGroundService.updaterDisposalDisposalUsageStatus(refId, code, currentUser,
                token , resourceCode, resourceId, clientMessageId);
        return CompletableFuture.completedFuture(null);
    }

}
