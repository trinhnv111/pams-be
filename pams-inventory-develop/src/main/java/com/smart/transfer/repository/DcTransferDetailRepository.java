package com.smart.transfer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.model.dto.DcTransferDetailsV2DTO;
import com.smart.transfer.model.response.AssignmentCardBranch;
import com.smart.transfer.model.response.CardMaterialDeliveryDispatchDetail;
import com.smart.transfer.model.response.MaterialTransferReceipt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Repository
public interface DcTransferDetailRepository extends JpaRepository<TransferDCTransferDetail, Integer> {


    @Query("""
                select d from TransferDCTransferDetail d 
                where d.dcTransferOrderID = :dcTransferOrderID 
                    and d.deleted = 0 
                    and (:tag = '' or d.tag = :tag)
                    and (:name = '' or d.commodityNameL2 like concat(:name, '%'))  
                    and (:code = '' or d.commodityCodeL2 = :code)    
            """)
    Page<TransferDCTransferDetail> findAllByDcTransferOrderID(Integer dcTransferOrderID, String name, String code, String tag, Pageable pageable);


    @Query("""
                select d from TransferDCTransferDetail d 
                where d.dcTransferOrderID = :dcTransferOrderID 
                    and (:tag = '' or d.tag = :tag)
                    and (:name = '' or d.commodityNameL2 like concat(:name, '%'))  
                    and (:code = '' or d.commodityCodeL2 = :code)    
            """)
    Page<TransferDCTransferDetail> findAllByDcTransferOrderIDAndDeleted(Integer dcTransferOrderID, String name, String code, String tag, Pageable pageable);




    @Query("""
         SELECT d FROM TransferDCTransferDetail d 
         WHERE d.dcTransferOrderID = :dcTransferOrderID 
           AND d.deleted = 0 
           AND (
                 TRIM(LOWER(:text)) = '' 
                 OR LOWER(d.commodityNameL2) LIKE CONCAT('%', TRIM(LOWER(:text)), '%') 
                 OR LOWER(d.tag) LIKE CONCAT('%', TRIM(LOWER(:text)), '%') 
                 OR LOWER(d.commodityCodeL2) LIKE CONCAT('%', TRIM(LOWER(:text)), '%')
               )
    """)
    Page<TransferDCTransferDetail> findAllDetailsByIdTagAndNameAndCode(Integer dcTransferOrderID, String text, Pageable pageable);


    List<TransferDCTransferDetail> findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(Integer dcTransferOrderId, Integer deleted);

    @Transactional
    @Modifying
    @Query("update RpDCTransferDetail d set d.deleted=:delete where d.dcTransferOrderID = :dcOrderId")
    void updateDeleted(int delete, int dcOrderId);

    @Transactional
    @Modifying
    @Query("UPDATE RpDCTransferDetail e SET e.status = :status WHERE e.dcTransferOrderID = :dcTransferOrderID")
    int markDetailsAsStatus(@Param("status") Integer status,@Param("dcTransferOrderID") Integer dcTransferOrderID);


    @Query(value = """
                SELECT
                    c.ToWarehouseId as warehouseId,
                    w.name AS warehouseName,
                    ct1.name AS nameL1,
                    cm.CommonName AS cardGroup,
                    ct.name AS nameL2,
                    ct.unit AS unit,
                    c.DCQuantityTransfer AS dcQuantityTransfer,
                    i.UnitPrice AS unitPrice,
                    (c.DCQuantityTransfer * i.UnitPrice) AS totalAmount,
                    c.DCTransferDetailsID as dcTransferDetailsID,
                    c.InventoryIDStr as inventoryIDStr
                from card.wh_DCTransferDetails c
                LEFT join card.wh_Warehouse w ON c.toWarehouseID = w.WarehouseID
                LEFT join card.wh_CommodityTypeCategory ct ON c.commodityCodeL2 = ct.Code
                LEFT join card.wh_CommodityTypeCategory ct1 ON ct.ParentID = ct1.CommodityTypeCategoryID
                LEFT join card.wh_Common_Card cm ON ct.CardGroup = cm.CommonCode
                LEFT join card.wh_Inventory i ON c.InventoryID = i.inventoryId
                WHERE c.Deleted = 0 and c.DCTransferOrderID = :dcTransferOrderId
            """, nativeQuery = true)
    List<AssignmentCardBranch> findAssignmentCardBranchDetailsByOrderId(@Param("dcTransferOrderId") Integer dcTransferOrderId);

//    @Query(value = """
//            SELECT DISTINCT
//                d.FromWarehouseID as warehouseId,
//                w1.Location as location,
//                d.CreatedFullName as createdFullName,
//                w2.name as warehouseName
//            from card.wh_DCTransferDetails c
//            LEFT join card.wh_DCTransferOrders d ON c.DCTransferOrderID = d.DCTransferOrderID
//            LEFT join card.wh_Warehouse w1 ON d.FromWarehouseID = w1.WarehouseID
//            LEFT join card.wh_Warehouse w2 ON c.ToWarehouseID = w2.WarehouseID
//            WHERE c.Deleted = 0 and c.DCTransferOrderID = :dcTransferOrderId
//        """, nativeQuery = true)

    @Query(value = """
            SELECT DISTINCT
                d.FromWarehouseID as warehouseId,
                w1.Location as location,
                tro.CreatedBy as createdFullName,
                w2.name as warehouseName
            FROM card.wh_DCTransferDetails c
            LEFT JOIN card.wh_DCTransferOrders d ON c.DCTransferOrderID = d.DCTransferOrderID
            LEFT JOIN card.wh_Warehouse w1 ON d.FromWarehouseID = w1.WarehouseID
            LEFT JOIN card.wh_Warehouse w2 ON c.ToWarehouseID = w2.WarehouseID
            LEFT JOIN card.wh_TransferDetails td ON c.TransferDetailsID = td.TransferDetailsID and d.type != 1
            LEFT JOIN card.wh_TransferOrders tro ON tro.TransferOrderID = td.TransferOrderID and d.type != 1
            WHERE c.Deleted = 0 and c.DCTransferOrderID = :dcTransferOrderId
        """, nativeQuery = true)

    List<MaterialTransferReceipt> findMaterialTransferReceiptByOrderId(@Param("dcTransferOrderId") Integer dcTransferOrderId);
    @Query(value = """
        SELECT
            w.name as warehouseName,
            c.ToWarehouseID as toWarehouseId,
            c.DCQuantityTransfer as dcQuantityTransfer,
            c.CommodityNameL2 as commodityNameL2
        from card.wh_DCTransferDetails c
        LEFT join card.wh_Warehouse w ON c.ToWarehouseID = w.WarehouseID
        WHERE c.Deleted = 0 and c.DCTransferOrderID = :dcTransferOrderId
    """, nativeQuery = true)
    List<CardMaterialDeliveryDispatchDetail> findCardMaterialDeliveryDispatchDetailsByOrderId(@Param("dcTransferOrderId") Integer dcTransferOrderId);
    List<TransferDCTransferDetail> findByDcTransferOrderIDAndDeleted(Integer dcTransferOrderID, Integer deleted);
    List<TransferDCTransferDetail> findAllByDcTransferOrderIDInAndDeletedOrderByCreatedDTGDesc(List<Integer> dcTransferOrderID, Integer deleted);


    TransferDCTransferDetail findByDcTransferDetailsIDAndDeleted(Integer dcTransferDetailsID, Integer deleted);


    Optional<TransferDCTransferDetail> findByTagAndDeleted(String tag, Integer deleted);

    List<TransferDCTransferDetail> findAllByTagAndDeleted(String tag, Integer deleted);



    @Query("""
        Select t from TransferDCTransferDetail t
                where t.deleted = 0 and t.toWarehouseID = :toWarehouseID  
                and t.dcTransferOrderID = :dcTransferOrderID
                and LOWER(t.location) = LOWER(:location)
                and t.inventoryID = :inventoryID
                and t.commodityCodeL2 = :commodityCodeL2       
        """)
    List<TransferDCTransferDetail> findAllByTransferOrderIdCTHType2(
            Integer dcTransferOrderID,
            Integer toWarehouseID,
            Integer inventoryID,
            String location,
            String commodityCodeL2
    );


    @Query("""
            SELECT new com.smart.transfer.model.dto.DcTransferDetailsV2DTO$getListNccResponse(
                  grnd.supplierName,
                  CAST(SUM(inv.quantity - inv.exportQuantity) AS integer),
                  grnd.supplierID,
                  inv.commodityCodeL2)
              FROM
                  TransferInventory inv
              JOIN
                  RrGoodsReceiptNoteDetail grnd
                  ON grnd.id = inv.goodsReceiptNoteDetailID 
              WHERE
                  inv.active = 1
                  AND inv.deleted = 0
                  AND inv.wareHouseID = :#{#request.wareHouseID}
                  AND (:#{#request.commodityCodeL2} is null or 
                  inv.commodityCodeL2 = :#{#request.commodityCodeL2})
                  AND (inv.quantity - inv.exportQuantity) > 0
              GROUP BY
                  grnd.supplierName, grnd.supplierID,inv.commodityCodeL2
        """)
    List<DcTransferDetailsV2DTO.getListNccResponse> getListNcc(DcTransferDetailsV2DTO.getListNccRequest request);

    @Query("""
        SELECT new com.smart.transfer.model.dto.DcTransferDetailsV2DTO$getByTagResponse(
                  o.status, o.fromWarehouseID, t)
                from TransferInventoryTag tag
                join TransferDCTransferDetail t on t.tag = tag.tag
                join TransferDCTransferOrder o on o.dcTransferOrderID = t.dcTransferOrderID
                where t.deleted = 0 and o.deleted = 0
                and tag.tag = :#{#request.tag} order by t.dcTransferDetailsID limit 1
        """)
    DcTransferDetailsV2DTO.getByTagResponse getByTag(DcTransferDetailsV2DTO.getByTag request);

    List<TransferDCTransferDetail> findAllByDcTransferOrderIDAndDeleted(Integer dcTransferOrderID, Integer deleted);

    List<TransferDCTransferDetail> findByDcTransferOrderID(Integer dcTransferOrderID);


    @Query("""
         select new com.smart.transfer.model.dto.DcTransferDetailsV2DTO$reportBGLoiHangThang(
                 ct.code,
                 ct.name,
                 ct.nameCardPortal,
                 SUM(CASE WHEN ord.transferBase = 'CM002.005' THEN detail.dcQuantityTransfer ELSE 0 END),
                 SUM(CASE WHEN ord.transferBase = 'CM002.006' THEN detail.dcQuantityTransfer ELSE 0 END),
                 SUM(CASE WHEN ord.transferBase = 'CM002.007' THEN detail.dcQuantityTransfer ELSE 0 END)
             )
             from DisposalCommodityTypeCategory ct
             left join TransferDCTransferDetail detail ON ct.code = detail.commodityCodeL2
             AND detail.deleted = 0
             left join TransferDCTransferOrder ord on detail.dcTransferOrderID = ord.dcTransferOrderID
             and ord.status = 12 and ord.error = true
             AND ord.deleted = 0
             and ord.fromWarehouseID IN (:fromWarehouseID)
             AND ord.createdDTG BETWEEN :startDate AND :endDate
             and ( :cardGroup is null or ct.cardGroup = :cardGroup )
             where ct.level = 3 AND ( :code is null or detail.commodityCodeL2 = :code )
             group by ct.code, ct.name, ct.nameCardPortal""")
    List<DcTransferDetailsV2DTO.reportBGLoiHangThang> reportByBgLoiHangThang (
            List<Integer> fromWarehouseID,
            String code,
            LocalDateTime startDate,
            LocalDateTime endDate,
            String cardGroup

    );

    List<TransferDCTransferDetail> findAllByDcTransferDetailsIDInAndDeleted(List<Integer> dcTransferDetailIDs, Integer deleted);

    List<TransferDCTransferDetail> findAllByDcTransferOrderIDInAndDeleted(List<Integer> dcTransferOrderIDs, Integer deleted);

    @Query("""
            SELECT new com.smart.transfer.model.dto.DcTransferDetailsV2DTO$getListNccResponse(
                  grnd.supplierName,
                  CAST(SUM(inv.quantity - inv.exportQuantity) AS integer),
                  grnd.supplierID,
                  inv.commodityCodeL2)
              FROM
                  TransferInventory inv
              JOIN
                  RrGoodsReceiptNoteDetail grnd
                  ON grnd.id = inv.goodsReceiptNoteDetailID 
              WHERE
                  inv.active = 1
                  AND inv.deleted = 0
                  AND inv.transferBaseError IS NOT NULL
                  AND inv.wareHouseID = :#{#request.wareHouseID}
                  AND (:#{#request.commodityCodeL2} is null or 
                  inv.commodityCodeL2 = :#{#request.commodityCodeL2})
                  AND (inv.quantity - inv.exportQuantity) > 0
              GROUP BY
                  grnd.supplierName, grnd.supplierID,inv.commodityCodeL2
        """)
    List<DcTransferDetailsV2DTO.getListNccResponse> getListNccWithTransferBaseError(DcTransferDetailsV2DTO.getListNccRequest request);

    @Transactional
    @Modifying
    @Query("update TransferDCTransferDetail d set d.keyMapping = null where d.dcTransferOrderID = :dcOrderId")
    void deleteKeyMappingByDCTransferOrderID(int dcOrderId);
}

