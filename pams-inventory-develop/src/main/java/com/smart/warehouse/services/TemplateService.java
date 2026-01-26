package com.smart.warehouse.services;


import org.springframework.core.io.Resource;

public interface TemplateService {
    Resource generateTemplates(Integer goodsReceiptNoteId);
}
