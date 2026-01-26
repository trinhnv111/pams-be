package com.smart.warehouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.warehouse.entity.WhInvoiceEntity;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<WhInvoiceEntity, Integer> {

    @Transactional
    @Modifying
    @Query("UPDATE WhInvoiceEntity e SET e.deleted = 1 WHERE e.goodsReceiptNoteId = :goodsReceiptNoteId")
    int markInvoicesAsDeleted(@Param("goodsReceiptNoteId") Integer goodsReceiptNoteId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = """
    UPDATE i SET i.Status = :status
    FROM card.wh_Invoice i
    WHERE i.GoodsReceiptNoteID = :goodsReceiptNoteId
    AND i.Deleted = 0
    """, nativeQuery = true)
    int updateStatusForInvoice(@Param("goodsReceiptNoteId") Long goodsReceiptNoteId,
                               @Param("status") Integer status);
    @Query(value = """
    SELECT SUM(COALESCE(i.VATAmount, 0)) AS TotalAmountSum
    from card.wh_Invoice i
    WHERE i.GoodsReceiptNoteID = :goodsReceiptNoteId
      AND COALESCE(i.Deleted, 0) = 0
    """, nativeQuery = true)
    BigDecimal calculateTotalAmountByGoodsReceiptNoteId(@Param("goodsReceiptNoteId") Long goodsReceiptNoteId);

    List<WhInvoiceEntity> findAllByGoodsReceiptNoteId (Integer goodsReceiptNoteId);
}