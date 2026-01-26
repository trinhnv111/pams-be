package com.smart.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.response.InventoryDto;
import com.smart.transfer.model.response.InventoryImportResponse;
import com.smart.transfer.model.response.InventoryInforBBBGDto;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
@Repository
public interface TransferInventoryRepository extends JpaRepository<TransferInventory, Integer> {
    @Query("SELECT i FROM TransferInventory i " +
            "WHERE i.commodityTypeCategoryID = :categoryId " +
            "AND i.wareHouseID = :warehouseId " +
            "AND i.goodsReceiptNoteDetailID = :grnDetailId " +
            "AND i.deleted = 0")
    Optional<TransferInventory> findByCommodityAndWarehouseAndGRN(
            @Param("categoryId") Integer categoryId,
            @Param("warehouseId") Integer warehouseId,
            @Param("grnDetailId") Integer grnDetailId
    );

    @Query("select distinct new com.smart.transfer.model.response.InventoryImportResponse" +
            "(inv.inventoryId, inv.commodityNameL2, inv.commodityCodeL2)" +
            "from TransferInventory inv " +
            "where inv.deleted = 0 " +
            "and :warehouseId is null or inv.wareHouseID = :warehouseId " +
            "order by inv.inventoryId")
    List<InventoryImportResponse> getInventoryByWarehouseId(Integer warehouseId);

    List<TransferInventory> findAllByCommodityNameL2In(Collection<String> commodityNameL2s);

    TransferInventory findByWareHouseIDAndCommodityTypeCategoryID(Integer wareHouseID, Integer commodityTypeCategoryID);


    List<TransferInventory> findByCommodityCodeL2AndWareHouseIDAndActiveOrderByCreatedDTGAsc(String codeL2, int warehouseId,int active);

    List<TransferInventory> findByCommodityCodeL2AndWareHouseIDAndActiveAndDeletedOrderByCreatedDTGAsc(String codeL2, int warehouseId,int active, int deleted);


    @Query("""
    Select i 
    from TransferInventory i left join TransferInventoryTag t  on t.inventoryId=i.inventoryId  and t.status = 1 
    where i.active = 1 
        and i.deleted <> 1 
        and i.wareHouseID=:warehouseId 
        and i.quantity > i.exportQuantity 
        and ('' = :tag or t.tag = :tag or not exists (
            select 1 from TransferInventoryTag t where t.tag = :tag and t.status = 1
            ))
""")
    List<TransferInventory> getListInventory(Integer warehouseId,String tag);

    void deleteByInventoryIdAndActive(Integer toInventoryID,Integer active);

    Optional<TransferInventory> findByInventoryIdAndDeleted(Integer inventoryId, Integer deleted);

    @Query("""
        SELECT new com.smart.transfer.model.response.InventoryInforBBBGDto(
            g.contractNo, d.assignmentCode, i.createdDTG)
            from TransferInventory i 
            left join InvGoodsReceiptNoteDetail d on d.id = i.goodsReceiptNoteDetailID 
            left join InvGoodsReceiptNote g on g.id = d.goodsReceiptNoteID 
            where i.active = 1 and d.deleted = 0 and g.deleted = 0
                and i.deleted = 0
                and i.inventoryId = :inventoryId 
             
    """)
    InventoryInforBBBGDto getBBGAndContractNoAndCreatedDTG(Integer inventoryId);

    ///  26/04/2025 Mkhai BEGINNNNNNNN
    @Query(value = """
        SELECT
            ISNULL((
                SELECT TOP 1 d.UnitPrice
                from card.wh_Inventory d
                WHERE d.Active = 1 AND d.Deleted = 0 
                AND d.CommodityCodeL2 IN ( SELECT b.Code FROM card.wh_CommodityTypeCategory b 
                WHERE KeyRule = 'ON_STELLA' AND b.Deleted = 0 AND b.Status = 21)
                and d.wareHouseID = :warehouseId
                ORDER BY d.CreatedDTG ASC
            ), 0) AS stellaPrice,
        
            ISNULL((
                SELECT TOP 1 d.UnitPrice
                from card.wh_Inventory d
                WHERE d.Active = 1 AND d.Deleted = 0 
                AND d.CommodityCodeL2 IN ( SELECT b.Code FROM card.wh_CommodityTypeCategory b 
                WHERE KeyRule = 'OFF_STELLA' AND b.Deleted = 0 AND b.Status = 21)
                and d.wareHouseID = :warehouseId
                ORDER BY d.CreatedDTG ASC
            ), 0) AS notStellaPrice       
    """, nativeQuery = true)
    Object[] getStellaPrice(Integer warehouseId);
    ///  26/04/2025 Mkhai ENDDDDDDDD


    @Query("""
    Select  new com.smart.transfer.model.response.InventoryDto$InventoryResponse(
            i, null, g.supplierName, g.supplierID)
    from TransferInventory i 
    left join TransferInventoryTag t  on t.inventoryId=i.inventoryId  and t.status = 1 
    left join RrGoodsReceiptNoteDetail g on g.id = i.goodsReceiptNoteDetailID
    where i.active = 1 
        and i.deleted <> 1 
        and i.wareHouseID=:warehouseId 
        and (:isView = 1 or i.quantity > i.exportQuantity )
        and ('' = :tag or t.tag = :tag or not exists (
            select 1 from TransferInventoryTag t where t.tag = :tag and t.status = 1
            ))
        group by i, g.supplierName, g.supplierID
""")
    List<InventoryDto.InventoryResponse> getListInventoryV2(Integer warehouseId, String tag, Integer isView);

    @Query(value = """
    SELECT TOP 1 * from card.wh_Inventory 
    WHERE deleted = 0 
      AND wareHouseID = :warehouseId 
      AND active = 1 
      AND commodityCodeL2 = :codeL2
      AND (Quantity - exportquantity) > 0 
    ORDER BY inventoryId ASC
    """, nativeQuery = true)
    TransferInventory findOldestByCommodityCodeL2AndWareHouseID(String codeL2, int warehouseId);

    @Query("""
        Select t from TransferDCTransferDetail t 
            where t.deleted = 0 and t.tag = :tag
    """)
    Optional<TransferDCTransferDetail> findByTagAndDeletedInDcTransferDetail(String tag);
    @Query("""
    SELECT COALESCE(SUM(t.quantity) - COALESCE(SUM(t.exportQuantity), 0), 0)
    FROM TransferInventory t 
    WHERE t.deleted = 0 
      AND t.active = 1 
      AND t.wareHouseID = :warehouseId 
      AND t.commodityCodeL2 = :code
""")
    Long calcInventoryRemaining(Integer warehouseId, String code);

    List<TransferInventory> findALlByCommodityCodeL2AndWareHouseIDOrderByInventoryIdAsc(String codeL2, int warehouseId);

    @Query("""
        Select i
        from TransferInventory i 
        left join TransferInventoryTag t  on t.inventoryId=i.inventoryId  and t.status = 1 
        left join RrGoodsReceiptNoteDetail g on g.id = i.goodsReceiptNoteDetailID 
        where i.active = 1 
            and i.deleted <> 1 
            and i.wareHouseID=:warehouseId 
            and i.commodityCodeL2=:codeL2 
            and g.supplierName=:supplierName 
        group by i, g.supplierName
    """)
    List<TransferInventory> findALlByCommodityCodeL2AndWareHouseIDAndSupplierName(String codeL2, int warehouseId, String supplierName);


    List<TransferInventory> findALlByCommodityCodeL2AndWareHouseIDAndDeletedAndActive(String commodityCodeL2, Integer wareHouseID, Integer deleted, Integer active);


    List<TransferInventory> findAllByCommodityCodeL2AndDeletedOrderByInventoryId(String commodityCodeL2, Integer deleted);

    List<TransferInventory> findALlByCommodityCodeL2InAndWareHouseIDAndDeletedAndActive(List<String> commodityCodeL2, Integer wareHouseID, Integer deleted, Integer active);

    @Query("""
        Select i
        from TransferInventory i 
        left join TransferInventoryTag t  on t.inventoryId=i.inventoryId  and t.status = 1 
        left join RrGoodsReceiptNoteDetail g on g.id = i.goodsReceiptNoteDetailID 
        where i.active = 1 
            and i.deleted <> 1 
            and i.wareHouseID=:warehouseId 
            and i.commodityCodeL2=:codeL2 
            and g.supplierName=:supplierName 
        group by i, g.supplierName order by i.inventoryId ASC
    """)
    List<TransferInventory> findALlByCommodityCodeL2AndWareHouseIDAndSupplierNameOrderByInventoryIdAsc(String codeL2, int warehouseId, String supplierName);

    @Query(value = """
            SELECT * FROM (
                SELECT *,
                ROW_NUMBER() OVER (
                            PARTITION BY CommodityCodeL2
                            ORDER BY inventoryId ASC
                        ) AS rn
                    from card.wh_Inventory
                    WHERE deleted = 0
                      AND wareHouseID = 1
                      AND active = 1
                      AND (Quantity - exportquantity) > 0
    	  ) e where e.rn = 1
    """, nativeQuery = true)
    List<TransferInventory> findOldestWareHouseID(int warehouseId);

    List<TransferInventory> findByWareHouseIDAndActiveAndDeletedOrderByCreatedDTGAsc(int warehouseId,int active, int deleted);

    @Query("""
    Select  new com.smart.transfer.model.response.InventoryDto$InventoryResponse(
            i,null, g.supplierName, g.supplierID)
    from TransferInventory i 
    left join TransferInventoryTag t  on t.inventoryId=i.inventoryId  and t.status = 1 
    left join RrGoodsReceiptNoteDetail g on g.id = i.goodsReceiptNoteDetailID
    where i.active = 1 
        and i.deleted <> 1 
        and (:warehouseId is null or i.wareHouseID=:warehouseId )
        and (:commodityCodeL2 is null or trim(i.commodityCodeL2) in (:commodityCodeL2))
        and (:isView = 1 or i.quantity > i.exportQuantity )
        group by i, g.supplierName, g.supplierID
""")
    List<InventoryDto.InventoryResponse> getListInventoryPartitionNCCByCommodityCodeL2In(Integer warehouseId,
                                                                                         List<String> commodityCodeL2,
                                                                                         Integer isView);

    List<TransferInventory> findByInventoryIdInAndDeletedAndActive(List<Integer> inventoryId, Integer deleted, Integer active);
    List<TransferInventory> findALlByCommodityCodeL2InAndWareHouseIDAndDeletedAndActiveOrderByInventoryIdAsc(List<String> commodityCodeL2,
                                                                                                             Integer wareHouseID,
                                                                                                             Integer deleted,
                                                                                                             Integer active);
    List<TransferInventory> findByInventoryIdInAndDeleted(List<Integer> inventoryId, Integer deleted);

    @Query("""
    Select  new com.smart.transfer.model.response.InventoryDto$InventoryResponse(
            i, null, g.supplierName, g.supplierID)
    from TransferInventory i 
    left join TransferInventoryTag t  on t.inventoryId=i.inventoryId  and t.status = 1 
    left join RrGoodsReceiptNoteDetail g on g.id = i.goodsReceiptNoteDetailID
    where i.active = 1 
        and i.deleted <> 1 
        and i.wareHouseID=:warehouseId 
        and i.transferBaseError IS NOT NULL 
        and (:isView = 1 or i.quantity > i.exportQuantity )
        and ('' = :tag or t.tag = :tag or not exists (
            select 1 from TransferInventoryTag t where t.tag = :tag and t.status = 1
            ))
        group by i, g.supplierName, g.supplierID
""")
    List<InventoryDto.InventoryResponse> getListInventoryV2WithTransferBaseError(Integer warehouseId, String tag, Integer isView);
    List<TransferInventory> findAllByInputCodeAndDeleted(String inputCode, Integer deleted);

}



