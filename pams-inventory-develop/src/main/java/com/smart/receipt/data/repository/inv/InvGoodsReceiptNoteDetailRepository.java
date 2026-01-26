package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNoteDetail;

import java.util.List;

@Repository
public interface InvGoodsReceiptNoteDetailRepository
    extends JpaRepository<InvGoodsReceiptNoteDetail, Long>,
        JpaSpecificationExecutor<InvGoodsReceiptNoteDetail> {

    Streamable<InvGoodsReceiptNoteDetail> findByGoodsReceiptNoteID(Long goodsReceiptNoteID);

    List<InvGoodsReceiptNoteDetail> findByGoodsReceiptNoteIDIn(List<Long> goodsReceiptNoteIDs);
}
