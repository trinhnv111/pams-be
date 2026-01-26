package com.smart.warehouse.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.smart.warehouse.model.response.InvoiceComparisonResponse;
import com.smart.warehouse.repository.GoodsReceiptNoteDetailRepository;
import com.smart.warehouse.repository.InvoiceRepository;
import com.smart.warehouse.services.InvoiceComparisonService;

import java.math.BigDecimal;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceComparisonServiceImpl implements InvoiceComparisonService {

    private final GoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;
    private final InvoiceRepository invoiceRepository;

    @Override
    public InvoiceComparisonResponse compareAmounts(Long goodsReceiptNoteId) {
        BigDecimal grnTotal = goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId);

        BigDecimal invoiceTotal = invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
        if (Objects.isNull(invoiceTotal)) {
            invoiceTotal = BigDecimal.valueOf(0);
        }
        if (Objects.isNull(grnTotal)) {
            grnTotal = BigDecimal.valueOf(0);
        }
        BigDecimal difference = grnTotal.subtract(invoiceTotal).abs();
        return new InvoiceComparisonResponse(
                goodsReceiptNoteId,
                grnTotal,
                invoiceTotal,
                difference
        );
    }

}
