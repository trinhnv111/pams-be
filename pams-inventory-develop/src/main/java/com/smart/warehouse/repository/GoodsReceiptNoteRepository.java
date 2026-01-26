package com.smart.warehouse.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.common.enums.Status;
import com.smart.warehouse.entity.WhGoodsReceiptNoteEntity;
import com.smart.warehouse.model.dto.WarehouseExcelTemplateDTO;
import com.smart.warehouse.model.dto.WordDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface GoodsReceiptNoteRepository extends JpaRepository<WhGoodsReceiptNoteEntity, Integer> {

    @Query(value = """
   SELECT DISTINCT grn FROM WhGoodsReceiptNoteEntity grn 
   LEFT JOIN FETCH grn.goodsReceiptNoteDetails details 
   LEFT JOIN FETCH grn.warehouse w
   WHERE grn.goodsReceiptNoteId = :id AND grn.deleted = 0
""")
    Optional<WhGoodsReceiptNoteEntity> findByIdAndDetailsFetched(@Param("id") Integer id);

    @Query(value = """
   SELECT DISTINCT grn FROM WhGoodsReceiptNoteEntity grn
   LEFT JOIN FETCH grn.invoices i 
   WHERE grn.goodsReceiptNoteId = :id AND grn.deleted = 0
""")
    Optional<WhGoodsReceiptNoteEntity> findByIdAndInvoicesFetched(@Param("id") Integer id);

    @Query(nativeQuery = true, value = """
        SELECT COALESCE(SUM(ap.TotalQuantity), 0) 
        from card.wh_AssignmentProduct ap
        join card.wh_Assignment a ON a.AssignmentID = ap.AssignmentID  
        WHERE a.ContractID = :contractId 
        AND a.Deleted = 0
        """)
    Integer calculateTotalContractQuantity(@Param("contractId") Integer contractId);

    @Query(nativeQuery = true, value = """
            SELECT COALESCE(SUM(ap.TotalQuantity), 0)
                FROM (
                    SELECT DISTINCT grd.AssignmentID
                    from card.wh_GoodsReceiptNote grn
                    join card.wh_GoodsReceiptNoteDetail grd
                        ON grn.GoodsReceiptNoteID = grd.GoodsReceiptNoteID
                    join card.wh_Assignment a
                        ON grd.AssignmentID = a.AssignmentID\s
                    join card.wh_AssignmentProduct ap
                        ON a.AssignmentID = ap.AssignmentID
                    WHERE a.ContractID = :contractId
                        AND ap.Status = :status
                        AND grn.Deleted = 0
                ) temp
                join card.wh_AssignmentProduct ap
                    ON temp.AssignmentID = ap.AssignmentID;
            
        """)
    Integer calculateTotalImportedQuantity(
            @Param("contractId") Integer contractId,
            @Param("status") Status status
    );

    @Query(value = """
        SELECT DISTINCT grn FROM WhGoodsReceiptNoteEntity grn
        LEFT JOIN FETCH grn.warehouse w
        WHERE (:code IS NULL OR LOWER(grn.code) LIKE LOWER(CONCAT('%', :code, '%')))
        AND (:contractNo IS NULL OR LOWER(grn.contractNo) LIKE LOWER(CONCAT('%', :contractNo, '%')))
        AND (:supplierName IS NULL OR LOWER(grn.supplierName) LIKE LOWER(CONCAT('%', :supplierName, '%')))
        AND (:status IS NULL OR grn.status = :status)
        AND (:warehouseId IS NULL OR grn.warehouseId = :warehouseId)
        AND grn.deleted = 0
        ORDER BY grn.updatedDTG DESC NULLS LAST, grn.createdDTG DESC
        """)
    Page<WhGoodsReceiptNoteEntity> search(
            @Param("code") String code,
            @Param("contractNo") String contractNo,
            @Param("supplierName") String supplierName,
            @Param("status") Status status,
            @Param("warehouseId") Integer warehouseId,
            Pageable pageable
    );
    @Query("""
        SELECT COALESCE(SUM(i.totalAmount), 0)
        FROM WhInvoiceEntity i 
        WHERE i.goodsReceiptNoteId = :receiptId
        AND i.deleted = 0
        """)
    BigDecimal calculateTotalInvoiceAmount(@Param("receiptId") Integer receiptId);

    @Query("""
        SELECT COALESCE(SUM(grd.quantityReceived), 0)
        FROM WhGoodsReceiptNoteDetailEntity grd
        WHERE grd.goodsReceiptNoteId = :receiptId
        AND grd.deleted = 0
        """)
    Integer calculateTotalReceivedQuantity(@Param("receiptId") Integer receiptId);

    @Query(nativeQuery = true, value = """
    WITH UniqueProducts AS (
    SELECT DISTINCT
        grn.ContractNo as contractNo,
        a.SignDTG as signDate,
        grn.SupplierName as supplierName,
        CONCAT(COALESCE(ap.CommodityNameL1, ''), ' ', COALESCE(ap.CommodityNameL2, '')) as productName,
        'Chất liệu cũ, giá trong HĐNT' as cardType,
        'Cái' as unit,
        ap.UnitPrice as unitPrice,
        ap.Quantity as quantity,
        ap.UnitPrice * ap.Quantity as totalAmount,
        SUM(grnd.QuantityReceived) as lockedQuantity,
        SUM(grnd.QuantityReceived) as requestLockQuantity,
        ap.CommodityCodeL2 as commodityCodeL2
    FROM card.wh_GoodsReceiptNote grn
    JOIN card.wh_GoodsReceiptNoteDetail grnd 
        ON grn.GoodsReceiptNoteID = grnd.GoodsReceiptNoteID
    JOIN card.wh_Assignment a 
        ON grnd.AssignmentID = a.AssignmentID
    JOIN card.wh_AssignmentProduct ap 
        ON a.AssignmentID = ap.AssignmentID
    WHERE grn.GoodsReceiptNoteID = :goodsReceiptNoteId
        AND grn.Deleted = 0
        AND grnd.Deleted = 0
        AND a.Deleted = 0
        AND ap.Deleted = 0
    GROUP BY
        grn.ContractNo,
        a.SignDTG,
        grn.SupplierName,
        CONCAT(COALESCE(ap.CommodityNameL1, ''), ' ', COALESCE(ap.CommodityNameL2, '')),
        ap.UnitPrice,
        ap.Quantity,
        ap.CommodityCodeL2
)
SELECT * FROM UniqueProducts;
                    """)
    List<WarehouseExcelTemplateDTO> findExcelTemplateData(@Param("goodsReceiptNoteId") Integer goodsReceiptNoteId);

    @Transactional
    @Modifying
    @Query("UPDATE WhGoodsReceiptNoteEntity e SET e.deleted = 1 WHERE e.goodsReceiptNoteId = :id")
    int markAsDeleted(@Param("id") Integer id);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = """
    UPDATE g SET g.Status = :status
    FROM card.wh_GoodsReceiptNote g
    WHERE g.GoodsReceiptNoteID = :goodsReceiptNoteId  
    AND g.Deleted = 0
    """, nativeQuery = true)
    int updateStatusForGoodsReceiptNote(@Param("goodsReceiptNoteId") Long goodsReceiptNoteId,
                                        @Param("status") Integer status);
    Optional<WhGoodsReceiptNoteEntity> findByGoodsReceiptNoteIdAndDeleted(Integer goodsReceiptNoteId, Integer deleted);
    @Query(value = """
            SELECT * FROM card.wh_GoodsReceiptNote 
            WHERE GoodsReceiptNoteID = :id 
            AND (Deleted IS NULL OR Deleted = 0)
            """, nativeQuery = true)
    Optional<WhGoodsReceiptNoteEntity> findByIdAndNotDeleted(@Param("id") Integer id);

    @Modifying
    @Transactional
    @Query(value = "UPDATE card.wh_GoodsReceiptNote SET Status = :status WHERE GoodsReceiptNoteID = :id", nativeQuery = true)
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);
    @Query(value = """
        select iv.CommodityCodeL2 as commodityCodeL2, iv.UnitPrice as unitPrice, sum(iv.Quantity) as quantityDelivered
        from card.wh_GoodsReceiptNote g
                 join card.wh_GoodsReceiptNoteDetail gd on g.GoodsReceiptNoteID = gd.GoodsReceiptNoteID
                 join card.wh_Inventory iv on iv.GoodsReceiptNoteDetailID = gd.GoodsReceiptNoteDetailID
        where g.Status = 12
          and g.Deleted = 0
          and gd.Deleted = 0
          and iv.Deleted = 0
    	  and iv.active = 1
          and g.ContractNo = :contractNo
    	  and iv.wareHouseID = :warehouseId
        group by iv.CommodityCodeL2, iv.UnitPrice;
    """, nativeQuery = true)
    List<WordDTO> findQuantityDelivered(@Param("contractNo") String contractNo, @Param("warehouseId") Integer
            warehouseId);

}