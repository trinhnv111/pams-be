package com.smart.warehouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.smart.warehouse.entity.WhGoodsReceiptNoteDetailEntity;
import com.smart.warehouse.model.dto.WarehouseWorldTemplateDTO;

import java.math.BigDecimal;
import java.util.List;

public interface GoodsReceiptNoteDetailRepository extends JpaRepository<WhGoodsReceiptNoteDetailEntity, Long> {
    @Query(nativeQuery = true, value = """
    WITH UniqueProducts AS (
        SELECT DISTINCT
            grn.Code as code,
            SUM(grnd.QuantityReceived) as quantityReceived,
            grn.SupplierName as supplierName,
            ap.CommodityNameL1 as commodityNameL1,
            ap.CommodityNameL2 as commodityNameL2,
            COALESCE(a.SignDTG, GETDATE()) as signDTG
        FROM card.wh_GoodsReceiptNote grn
        JOIN card.wh_GoodsReceiptNoteDetail grnd
            ON grn.GoodsReceiptNoteID = grnd.GoodsReceiptNoteID
        JOIN card.wh_Assignment a
            ON grnd.AssignmentID = a.AssignmentID
        JOIN card.wh_AssignmentProduct ap
            ON a.AssignmentID = ap.AssignmentID
        WHERE grn.GoodsReceiptNoteID = :id
            AND grn.Deleted = 0
            AND grnd.Deleted = 0
            AND a.Deleted = 0
            AND ap.Deleted = 0
        GROUP BY
            grn.Code,
            grn.SupplierName,
            ap.CommodityNameL1,
            ap.CommodityNameL2,
            a.SignDTG
    )
    SELECT * FROM UniqueProducts;
""")
    List<WarehouseWorldTemplateDTO> findByGoodsReceiptNoteIdCustom(@Param("id") Integer id);

    @Transactional
    @Modifying
    @Query("UPDATE WhGoodsReceiptNoteDetailEntity e SET e.deleted = 1 WHERE e.goodsReceiptNoteId = :goodsReceiptNoteId")
    int markDetailsAsDeleted(@Param("goodsReceiptNoteId") Integer goodsReceiptNoteId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = """
    UPDATE d SET d.Status = :status
    FROM card.wh_GoodsReceiptNoteDetail d
    WHERE d.GoodsReceiptNoteID = :goodsReceiptNoteId
    AND d.Deleted = 0
    """, nativeQuery = true)
    int updateStatusForGoodsReceiptNoteDetail(@Param("goodsReceiptNoteId") Long goodsReceiptNoteId,
                                              @Param("status") Integer status);
    @Query(nativeQuery = true, value = """
     SELECT  SUM(COALESCE(b.TotalAmount, 0)) as totalAmount
        from card.wh_GoodsReceiptNote a
        join card.wh_GoodsReceiptNoteDetail b on a.GoodsReceiptNoteID = b.GoodsReceiptNoteID
        WHERE a.GoodsReceiptNoteID = :goodsReceiptNoteId
        GROUP BY b.GoodsReceiptNoteID
""")
    BigDecimal calculateTotalAmountBeforeVat(@Param("goodsReceiptNoteId") Long goodsReceiptNoteId);
    List<WhGoodsReceiptNoteDetailEntity> findByGoodsReceiptNoteId(Integer goodsReceiptNoteId);

}