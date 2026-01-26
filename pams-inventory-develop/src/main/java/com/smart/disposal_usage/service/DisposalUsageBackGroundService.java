package com.smart.disposal_usage.service;

public interface DisposalUsageBackGroundService {

    void readingFileExportUsing(String importType, byte[] file, String currentCode,
                                String currentUser, String fileName,
                                String token , String resourceCode, String resourceId,
                                String clientMessageId);
    void updaterDisposalDisposalUsageStatus(Long refId, String code,
                                            String currentUser, String token , String resourceCode,
                                            String resourceId, String clientMessageId);

}
