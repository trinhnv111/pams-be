package com.smart.warehouse.repository.custom.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.warehouse.model.dto.InvoiceDTO;
import com.smart.warehouse.repository.custom.InvoiceRepositoryCustom;

import java.util.HashMap;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class InvoiceRepositoryCustomImpl extends CardSchemaBaseRepository implements InvoiceRepositoryCustom {

    @Override
    public Page<InvoiceDTO> searchInvoices(Long goodsReceiptNoteId, Pageable pageable) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        query.append(" SELECT i.InvoiceID as invoiceId, ")
                .append(" i.GoodsReceiptNoteID as goodsReceiptNoteId, ")
                .append(" w.Name as branchCode, ")
                .append(" i.InvoiceType as invoiceType, ")
                .append(" i.InvoiceNo as invoiceNo, ")
                .append(" i.InvoiceDTG as invoiceDTG, ")
                .append(" i.InvoiceForm as invoiceForm, ")
                .append(" i.InvoiceSerial as invoiceSerial, ")
                .append(" i.SupplierTaxCode as supplierTaxCode, ")
                .append(" i.SupplierName as supplierName, ")
                .append(" i.SubtotalAmount as subtotalAmount, ")
                .append(" i.VATRate as vatRate, ")
                .append(" i.VATAmount as vatAmount, ")
                .append(" i.AdditionalFee as additionalFee, ")
                .append(" i.TotalAmount as totalAmount, ")
//                .append(" CASE WHEN i.IsCommitment = 1 THEN 'Có' ELSE 'Không' END as isCommitment, ")
                .append(" i.IsCommitment as isCommitment, ")
                .append(" i.CreatedDTG as createdDTG, ")
                .append(" i.CreatedFullName as createdFullName ")
                .append(" FROM card.wh_Invoice i ")
                .append(" JOIN card.wh_Warehouse w on w.GLCode = i.BranchCode ")
                .append(" WHERE 1=1 ")
                .append(" AND i.Deleted = 0 ");

        if (goodsReceiptNoteId != null) {
            query.append(" AND i.GoodsReceiptNoteID = :goodsReceiptNoteId ");
            params.put("goodsReceiptNoteId", goodsReceiptNoteId);
        }

        return getListPagination(
                query.toString(),
                params,
                BaseRequest.builder()
                        .page(pageable.getPageNumber())
                        .size(pageable.getPageSize())
                        .build(),
                InvoiceDTO.class,
                "createdDTG DESC"
        );
    }
}


