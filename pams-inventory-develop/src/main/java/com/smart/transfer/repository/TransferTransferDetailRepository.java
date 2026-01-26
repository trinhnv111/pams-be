package com.smart.transfer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.transfer.entity.TransferCommodityTypeCategory;
import com.smart.transfer.entity.TransferTransferDetail;
import com.smart.transfer.model.dto.AccessoryDTO;
import com.smart.transfer.model.dto.InvTransferDetailDTO;
import com.smart.transfer.model.dto.InventoryContractDTO;

import java.util.Collection;
import java.util.List;
import java.util.Optional;


@Repository
public interface TransferTransferDetailRepository extends JpaRepository<TransferTransferDetail, Integer> {
@Query("SELECT td FROM TransferTransferDetail td " +

        "WHERE td.deleted = 0 AND td.deleted = 0 AND td.transferOrderId = :transferOrderId"
)
Page<TransferTransferDetail> findAllByCommodityTypeCategoryIdWithPagination(Integer transferOrderId, Pageable pageable);

    @Query(value = """

            WITH TransferDetails AS (
        SELECT TransferDetailsID
        from card.wh_TransferDetails
        WHERE TransferOrderID = :transferOrderId
        AND Deleted = 0
    ),
    InventoryFromContract AS (
        SELECT DISTINCT
            td.TransferDetailsID,
            (SELECT DISTINCT STUFF(
                (
                    SELECT ',' + CAST(tic2.InventoryID AS VARCHAR(20))
                    from card.wh_TransferInventoryContract tic2
                    WHERE tic2.TransferDetailsID = td.TransferDetailsID
                    AND tic2.Deleted = 0
                    FOR XML PATH('')
                ), 1, 1, ''
            )) as allInventoryIds
        FROM TransferDetails td
    ),
    ParentInventories AS (
        SELECT DISTINCT
            ifc.TransferDetailsID,
            MIN(i.commodityTypeCategoryID) as mainCommodityId,
            (SELECT DISTINCT STUFF(
                (
                    SELECT DISTINCT ',' + CAST(sp.value AS VARCHAR(20))
                    from card.wh_TransferInventoryContract tic
                    join card.wh_Inventory inv ON tic.InventoryID = inv.inventoryId
                    CROSS APPLY STRING_SPLIT(inv.InventoryParentId, ',') sp
                    WHERE tic.TransferDetailsID = ifc.TransferDetailsID
                    AND inv.Deleted = 0
                    FOR XML PATH('')
                ), 1, 1, ''
            )) as allInventoryParentIds,
            ifc.allInventoryIds
        FROM InventoryFromContract ifc
        join card.wh_Inventory i ON i.inventoryId IN (
            SELECT value
            FROM STRING_SPLIT(ifc.allInventoryIds, ',')
        )
        WHERE i.Deleted = 0
        GROUP BY ifc.TransferDetailsID, ifc.allInventoryIds
    ),
    InventoryAccessories AS (
        SELECT
            pi.TransferDetailsID,
            pi.mainCommodityId,
            inv.commodityTypeCategoryID,
            inv.Quantity as inventoryQuantity,
            inv.inventoryId
        FROM ParentInventories pi
        CROSS APPLY STRING_SPLIT(pi.allInventoryParentIds, ',') sp
        join card.wh_Inventory inv ON CAST(sp.value AS INT) = inv.inventoryId
        WHERE inv.Deleted = 0
        AND inv.wareHouseID = (
            SELECT FromWarehouseID
            from card.wh_TransferOrders
            WHERE TransferOrderID = :transferOrderId
        )
    )
    SELECT
        ia.commodityTypeCategoryID as commodityTypeCategoryId,
        ctc.Name as name,
        ctc.Code as code,
        ctc.BreadCrumbCode as breadCrumbCode,
        ISNULL(ia.inventoryQuantity, 0) as inventoryQuantity,
        ia.inventoryId as inventoryId,
        ia.TransferDetailsID as transferDetailsId
    FROM InventoryAccessories ia
    join card.wh_CommodityTypeCategory ctc
        ON ia.commodityTypeCategoryID = ctc.CommodityTypeCategoryID
    WHERE ctc.Deleted = 0
    ORDER BY ia.TransferDetailsID, ia.commodityTypeCategoryID
    """, nativeQuery = true)
    List<AccessoryDTO> findAccessoryDetails(@Param("transferOrderId") Integer transferOrderId);

    @Query(value = """
    SELECT 
        tic.ContractNo as contractNo,
        i.UnitPrice as unitPrice,
        i.Quantity as quantity,
        i.CreatedDTG as receiptDate,
        tic.AssignmentCode as assignmentCode,
        i.InventoryID as inventoryId,
        ISNULL(tic.TransferQuantity, 0) as transferQuantity
    from card.wh_TransferDetails td
    join card.wh_TransferInventoryContract tic ON tic.TransferDetailsID = td.TransferDetailsID
    join card.wh_Inventory i ON i.inventoryId = tic.InventoryID
    WHERE td.TransferDetailsID = :transferDetailId
        AND td.Deleted = 0
        AND i.Deleted = 0
        AND tic.Deleted = 0
    ORDER BY i.CreatedDTG ASC
    """, nativeQuery = true)
    List<InventoryContractDTO> findInventoryContracts(@Param("transferDetailId") Integer transferDetailId);
    @Query("SELECT td.transferDetailsId FROM TransferTransferDetail td WHERE td.transferOrderId = :transferOrderId")
    List<Integer> findTransferDetailIdsByTransferOrderId(@Param("transferOrderId") Integer transferOrderId);

    @Transactional
    @Modifying
    @Query("UPDATE TransferTransferDetail e SET e.deleted = 1 WHERE e.transferOrderId = :transferOrderId")
    int markDetailsAsDeleted(@Param("transferOrderId") Integer transferOrderId);

    @Transactional
    @Modifying
    @Query("UPDATE TransferTransferDetail e SET e.status = :status WHERE e.transferOrderId = :transferOrderId")
    int markDetailsAsStatus(@Param("status") Integer status,@Param("transferOrderId") Integer transferOrderId);


    @Query("SELECT td FROM TransferTransferDetail td WHERE td.transferOrderId = :transferOrderId AND " +
            "td.commodityTypeCategoryId = :commodityTypeCategoryId AND td.deleted = :deleted")
    Optional<TransferTransferDetail> findFirstByTransferOrderAndCommodityTypeCategoryIdAndDeleted(
            @Param("transferOrderId") Integer transferOrderId,
            @Param("commodityTypeCategoryId") TransferCommodityTypeCategory commodityTypeCategoryId,
            @Param("deleted") Integer deleted
    );
    @Query("SELECT new com.smart.transfer.model.dto.InvTransferDetailDTO(detail.transferDetailsId, " +
            "detail.transferOrderId," +
            " detail.commodityTypeCategoryId, detail.quantityOrder, detail.quantityTransfer, detail.status, ctce.code , " +
            "ctce.name, ctce.unit ,detail.deleted, ctce.parentId, ctce.cardGroup)" +
            "from TransferTransferDetail detail " +
            "left join TransferCommodityTypeCategory ctce on ctce.commodityTypeCategoryId = detail.commodityTypeCategoryId" +
            " and ctce.deleted = 0" +
            "where detail.deleted = 0 " +
            "and (:transferOrderID is null or detail.transferOrderId in :transferOrderID)")
    List<InvTransferDetailDTO> findAllByTransferOrderIDInAndDeleted(Collection<Integer> transferOrderID);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = """
    UPDATE card.wh_TransferDetails 
    SET Status = :status 
    WHERE TransferOrderID = :transferOrderId 
    AND Deleted = 0 
    """, nativeQuery = true)
    int updateDetailStatus(@Param("transferOrderId") Long transferOrderId,
                           @Param("status") Integer status);


    @Query("SELECT td FROM TransferTransferDetail td WHERE td.transferOrderId = :transferOrderId AND td.deleted = :deleted")
    List<TransferTransferDetail> findAllByTransferOrderAndDeleted(
            @Param("transferOrderId") Integer transferOrderId,
            @Param("deleted") Integer deleted
    );


}
