package com.smart.receipt.data.model.request.inv;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.receipt.data.entity.inv.InvAssignment;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNoteDetail;
import com.smart.receipt.data.entity.inv.InvInvoice;

import java.util.Collection;
import java.util.Collections;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GoodsReceiptNoteCreateOutput {
    //output
    private Collection<InvAssignment> assignment = Collections.emptyList();
    private Collection<InvGoodsReceiptNoteDetail> invGoodsReceiptNoteDetails = Collections.emptyList();
    private InvGoodsReceiptNote goodsReceiptNote;
    private Collection<InvInvoice> invoices = Collections.emptyList();
}
