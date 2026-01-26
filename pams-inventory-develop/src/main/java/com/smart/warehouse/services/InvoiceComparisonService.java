package com.smart.warehouse.services;

import com.smart.warehouse.model.response.InvoiceComparisonResponse;

public interface InvoiceComparisonService {
    InvoiceComparisonResponse compareAmounts(Long goodsReceiptNoteId);
}
