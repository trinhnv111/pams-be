package com.smart.warehouse.repository.custom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.warehouse.model.dto.InvoiceDTO;

public interface InvoiceRepositoryCustom {
    Page<InvoiceDTO> searchInvoices(Long goodsReceiptNoteId, Pageable pageable);
}
