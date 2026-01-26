package com.smart.transfer.service;

import org.springframework.scheduling.annotation.Async;

public interface DCTransferBackgroundService {
    void createDCTransferBackgroundFullTransactionRun(Integer refId, String token, String resourceCode,
                                                      String resourceId, String clientMessageId,
                                                      String currentUser, Integer status);

}
