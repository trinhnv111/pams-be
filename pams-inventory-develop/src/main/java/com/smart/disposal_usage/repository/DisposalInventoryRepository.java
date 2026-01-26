package com.smart.disposal_usage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.disposal_usage.model.dto.IInventory;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.model.response.IIventoryAndWareHouseName;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DisposalInventoryRepository extends JpaRepository<DisposalInventory, Integer>,
        JpaSpecificationExecutor<DisposalInventory> {

    /// HoanNNT SSV - 18/4 - xóa 2 hàm k dùng

    List<DisposalInventory> findByWarehouseIDAndActive(Integer wareHouseID, Integer active);

    /// HoanNNT - SSV - 14/05
    @Query(value = """
            Select
                i.inventoryId ,
                i.commodityTypeCategoryID,
                i.wareHouseID,
                i.goodsReceiptNoteDetailID,
                wctc.Name commodityNameL2,
                wctc.Code commodityCodeL2,
                ISNULL(i.quantity, 0) as quantity,
                ISNULL(i.exportquantity,0) as exportquantity,
                i.unitPrice,
                wc.commonName as cardGroup,
                w.commonName as cardIssuer,
                p.parentName,
                p.publicationPrice
            from
                card.wh_inventory i
            left join card.wh_CommodityTypeCategory wctc on
                i.commodityTypeCategoryID = wctc.CommodityTypeCategoryID
            left join card.wh_Common_Card wc on
                wctc.CardGroup = wc.CommonCode
            left join card.wh_Common_Card w on
                wctc.CardIssuer = w.CommonCode
            left join (SELECT
                       gr.CommondityConfigCode,
                       SUM(gr.publicationPrice) as publicationPrice,
                       STRING_AGG(gr.parentName, ', ') as parentName
                       FROM (
                            SELECT
                             b.CommondityConfigCode,
                             SUM(c.UnitPrice) as publicationPrice,
                             STRING_AGG(c.CommodityNameL2, ', ') as parentName
                             FROM  card.wh_CommodityConfigDetail b
                             LEFT JOIN (
                                 SELECT d.CommodityCodeL2, d.UnitPrice, d.wareHouseID, d.CommodityNameL2,
                                         ROW_NUMBER() OVER (PARTITION BY d.CommodityCodeL2 ORDER BY d.CreatedDTG DESC) AS rn
                                    FROM card.wh_Inventory d
                                    WHERE d.Active = 1 AND d.Deleted = 0 and d.wareHouseID = :wareHouseID
                             ) c ON b.CommodityCode52 = c.CommodityCodeL2 AND c.rn = 1
                             WHERE c.wareHouseID = :wareHouseID
                             GROUP BY b.CommondityConfigCode, b.CommodityCode52, c.wareHouseID
                          ) gr GROUP BY gr.CommondityConfigCode
                        ) p on i.InventoryParentId = p.CommondityConfigCode 
            
            where
                i.wareHouseID = :wareHouseID
                AND i.active = 1
                AND i.Deleted = 0
                AND (:name = '' or wctc.Name like concat( '%',:name,'%'))
                AND (wctc.Code like concat( :code,'%') or wctc.Code in :exceptionListCode  )
            """,nativeQuery = true)
    List<IInventory> findInventoryByWarehouseId(int wareHouseID, String name, String code, List<String>  exceptionListCode);


    List<DisposalInventory> findAllByCommodityCodeL2LikeAndWarehouseID(String commodityCodeL2, Integer wareHouseID);

    List<DisposalInventory> findAllByInventoryIdIn(List<Integer> ids);

    Optional<DisposalInventory> findByInventoryId(int inventoryId);

    List<DisposalInventory> findAllByCommodityCodeL2(String commodityCodeL2); /// HoanNNT SSV - 18/4

    List<DisposalInventory> findAllByWarehouseIDInAndActive(List<Integer> warehouseID, Integer active);

    List<DisposalInventory> findByCommodityCodeL2AndWarehouseIDAndActiveOrderByCreatedDTGAsc(String codePublication, Long id, Integer inventoryActive);
    @Query(value = "SELECT i.UnitPrice from card.wh_Inventory i WHERE i.inventoryId = :inventoryId AND i.Active = 1", nativeQuery = true)
    BigDecimal findUnitPriceByInventoryId(@Param("inventoryId") Integer inventoryId);

    @Query(value = "SELECT a.* from card.wh_Inventory a " +
            "WHERE EXISTS ( " +
            "  SELECT 1 from card.wh_Inventory b " +
            "  CROSS APPLY STRING_SPLIT(b.InventoryParentId, ',') sp " +
            "  WHERE b.inventoryId IN (:ids) AND CAST(sp.value AS INT) = a.inventoryId " +
            ")",
            nativeQuery = true)
    List<DisposalInventory> findInventoryParentByListId(@Param("ids") List<Integer> ids);

    List<DisposalInventory> findByWarehouseIDAndActiveAndDeleted(Integer warehouseID, Integer active, Integer deleted);

    // 21/04/2025 Mkhai BEGINNNNNNNNNNN
    @Query(value = """
        SELECT top 1 *
        from card.wh_Inventory
        WHERE wareHouseID = :wareHouseID
          AND Active = 1
          AND CommodityCodeL2 in (:commodityCodeL2)
          AND Quantity > 0
        ORDER BY CreatedDTG ASC
    """, nativeQuery = true)
    List<DisposalInventory> findInventoriesByWarehouseIDAndCommodityCodeL2In(Integer wareHouseID, List<String> commodityCodeL2);
    // 21/04/2025 Mkhai ENDDDDDDDDDDDD
    // 24/04/2025 BUG-C0425-0260 BEGINNNNNNNNNNN
    @Query(value = """
        SELECT new com.smart.disposal_usage.model.response.IIventoryAndWareHouseName(
            w.id, w.name, i.commodityNameL2, i.commodityCodeL2)
              from DisposalInventory i
            left join DisposalWarehouse w on i.warehouseID = w.id
        where i.deleted = 0 and i.active = 1 and w.deleted = 0
            and i.inventoryId = :inventoryId
    """)
    IIventoryAndWareHouseName findWarehouseNameAndInventory(Integer inventoryId);
    // 24/04/2025 BUG-C0425-0260 ENDDDDDDDDDDDD

    List<DisposalInventory> findAllByCommodityCodeL2InAndDeletedAndActive(List<String> commodityCodeL2s,
                                                                          Integer deleted,
                                                                          Integer active);// 14/05/2025 HoanNNT END

}
