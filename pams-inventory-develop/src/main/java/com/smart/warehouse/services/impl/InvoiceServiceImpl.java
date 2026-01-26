package com.smart.warehouse.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.warehouse.model.dto.InvoiceDTO;
import com.smart.warehouse.repository.custom.InvoiceRepositoryCustom;
import com.smart.warehouse.services.InvoiceService;

@Service
@Slf4j
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepositoryCustom invoiceRepositoryCustom;

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceDTO> searchInvoices(Long goodsReceiptNoteId, Integer page, Integer size) {
        log.info("Get invoices for goods receipt note: {}", goodsReceiptNoteId);
        try {
            return invoiceRepositoryCustom.searchInvoices(goodsReceiptNoteId, PageRequest.of(page, size));
        } catch (Exception e) {
            log.error("Error getting invoices for goods receipt note {}: {}", goodsReceiptNoteId, e.getMessage());
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
}
