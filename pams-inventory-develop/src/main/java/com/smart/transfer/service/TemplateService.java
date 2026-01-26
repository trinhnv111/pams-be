package com.smart.transfer.service;

import org.springframework.core.io.Resource;

public interface TemplateService {
    byte[] exportDocTransferDetail (Integer goodsReceiptNoteId);

    Resource generateZipReceptionListFile1(Integer id);
}
