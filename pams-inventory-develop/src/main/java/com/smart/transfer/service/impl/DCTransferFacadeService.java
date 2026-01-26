package com.smart.transfer.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DCTransferFacadeService {

    private final DCTransferAsyncExecutor asyncExecutor;

    public DCTransferFacadeService(DCTransferAsyncExecutor asyncExecutor) {
        this.asyncExecutor = asyncExecutor;
    }

    public void startDCTransfer(Integer refId, String token, String resourceCode, String resourceId,
                                String clientMessageId, String currentUser, Integer status) {
        // validate nhanh
        log.info("DCTransferBackgroundServiceImpl : Chạy luồng ngầm DCTransferFacadeService ID lệnh Đề nghị: " + refId
                +" với STATUS " + status);
        // log audit
        asyncExecutor.runAsync(refId, token,
                resourceCode, resourceId, clientMessageId, currentUser, status);
    }
}
