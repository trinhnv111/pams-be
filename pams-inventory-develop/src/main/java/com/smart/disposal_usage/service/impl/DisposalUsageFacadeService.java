package com.smart.disposal_usage.service.impl;

import com.smart.common.approval_process.model.dto.AdmAttachmentDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DisposalUsageFacadeService {

    private final DisposalUsageAsyncExecutor asyncExecutor;
    public DisposalUsageFacadeService(DisposalUsageAsyncExecutor asyncExecutor) {
        this.asyncExecutor = asyncExecutor;
    }

    public void startImportNormalCard(String importType, byte[] file, String currentCode,
                                      String currentUser, String fileName,
                                      String token , String resourceCode, String resourceId,
                                      String clientMessageId) {
        // validate nhanh
        log.info("DisposalUsageFacadeService : Chạy Import file ngầm với Mã lệnh Xuất dùng: " + currentCode);
        // log audit
        asyncExecutor.runAsyncReadingFileExportUsing(importType,file, currentCode, currentUser, fileName, token,
                resourceCode, resourceId, clientMessageId);
    }

    public void updaterDisposalDisposalUsageStatus(Long refId, String code,
                                                   String currentUser, String token , String resourceCode,
                                                   String resourceId, String clientMessageId) {
        log.info("DisposalUsageFacadeService : Xử lý MO luồng xuất dùng mã đề nghị " + code
                + " Bắt đầu TỪ CHỐI lệnh bị từ chối");
        asyncExecutor.updaterDisposalDisposalUsageStatus(refId, code, currentUser,
                token , resourceCode, resourceId, clientMessageId);
    }

}
