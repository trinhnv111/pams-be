package com.smart.warehouse.services;

import org.springframework.data.domain.Page;
import com.smart.warehouse.model.dto.InvoiceDTO;

public interface InvoiceService {
    Page<InvoiceDTO> searchInvoices(Long goodsReceiptNoteId, Integer page, Integer size);
}
