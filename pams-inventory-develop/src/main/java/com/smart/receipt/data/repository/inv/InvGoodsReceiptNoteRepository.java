package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;

import java.util.Collection;
import java.util.List;

@Repository
public interface InvGoodsReceiptNoteRepository
    extends JpaRepository<InvGoodsReceiptNote, Long>,
        JpaSpecificationExecutor<InvGoodsReceiptNote> {
    List<InvGoodsReceiptNote> findAllByCodeIn (Collection<String> codes);
    List<InvGoodsReceiptNote> findAllByStatusInAndDeleted (Collection<Integer> status, Integer deleted);
}
