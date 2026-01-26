package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;
import com.smart.receipt.data.entity.inv.InvInvoice;

@Repository
public interface InvInvoiceRepository
    extends JpaRepository<InvInvoice, Long>, JpaSpecificationExecutor<InvInvoice> {

    Streamable<InvInvoice> findByGoodsReceiptNoteID(InvGoodsReceiptNote goodsReceiptNote);
}
