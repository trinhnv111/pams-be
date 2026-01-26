package com.smart.warehouse.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceComparisonResponse {
    private Long goodsReceiptNoteId;
    private BigDecimal totalGRNAmountBeforeVat;
    private BigDecimal totalInvoiceAmount;
    private BigDecimal difference;
}
