package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpInventory;
import com.smart.report.model.response.*;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface RpInventoryRepository extends JpaRepository<RpInventory, Integer> {

    @Query(value = """
                   SELECT inv.CommodityCodeL1 AS commodityCodeL1,
                                                                MAX(inv.CommodityNameL1) AS commodityNameL1,
                                                                inv.CommodityCodeL2 AS commodityCodeL2,
                                                                MAX(inv.CommodityNameL2) AS commodityNameL2,
                                                                gn.Code AS goodReceiptNoteCode,
                                                                MAX(gn.CreatedDTG) AS updatedDTG,
                                                                MAX(cat.Unit) AS catUnit,
                                                                inv.UnitPrice AS invUnitPrice,
                                                                SUM(ISNULL(inv.Quantity,0) - ISNULL(inv.exportquantity,0)) AS invQuantity,
                                                                cat.NameCardPortal AS nameCardPortal
                                                         FROM card.wh_Inventory inv
                                                         JOIN card.wh_GoodsReceiptNoteDetail wGRND
                                                             ON inv.GoodsReceiptNoteDetailID = wGRND.GoodsReceiptNoteDetailID
                                                             AND wGRND.Deleted = 0
                                                         JOIN card.wh_GoodsReceiptNote gn
                                                             ON wGRND.GoodsReceiptNoteID = gn.GoodsReceiptNoteID
                                                             AND gn.Deleted = 0
                                                         JOIN card.wh_Warehouse wh
                                                             ON wh.WarehouseID = inv.wareHouseID
                                                             AND wh.Deleted = 0
                                                         JOIN card.wh_CommodityTypeCategory cat
                                                             ON cat.CommodityTypeCategoryID = inv.CommodityTypeCategoryID
                                                             AND cat.Deleted = 0
                                                         WHERE inv.Deleted = 0
                                                           AND (ISNULL(inv.Quantity,0) - ISNULL(inv.exportquantity,0)) > 0
                                                           AND (inv.WarehouseID IN :warehouseId)
                                                           AND (inv.CreatedDTG < DATEADD(SECOND, -1, DATEADD(DAY, 1, :endDate)))
                                                           AND (inv.CommodityTypeCategoryID IN :commodityTypes)
                   										AND inv.active = 1
                                                         GROUP BY inv.CommodityCodeL2, gn.Code, inv.UnitPrice, inv.CommodityCodeL1,cat.NameCardPortal;
            """, nativeQuery = true)
    List<IWarehouseInventoryReport> warehouseInventoryReport(@Param("warehouseId") List<Integer> warehouseId,
                                                             @Param("commodityTypes") List<Integer> commodityTypes,
                                                             @Param("endDate") String endDate);

    @Query(value = """
            select 
                    wh.Code as wareHouseCode,
                    wh.Name as wareHouseName,
                    inv.CommodityCodeL2 as commodityCodeL2,
                   inv.CommodityNameL2 as commodityNameL2,
                   sum(inv.Quantity) as invQuantity
            from card.wh_Inventory inv
            join card.wh_Warehouse wh on wh.WarehouseID = inv.wareHouseID and wh.Deleted = 0
            where inv.Deleted = 0
            and (inv.WarehouseID IN :warehouseIds)
            and (inv.CreatedDTG <= DATEADD(DAY, 1, :endDate))
            and (inv.Quantity > 0)
            and (inv.CommodityCodeL2 like '51%' or inv.CommodityCodeL2 like '53%' )
            group by wh.Code, wh.Name, inv.CommodityCodeL2, inv.CommodityNameL2
            """, nativeQuery = true)
    List<IHoReportResponse> HOReport(@Param("warehouseIds") List<Integer> warehouseIds,
                                     @Param("endDate") String endDate);

    @Query(value = """
    SELECT 
        inv.commodityTypeCategoryID as commodityTypeCategoryID,
        inv.wareHouseID as wareHouseID,
        wh.Code as warehouseCode,
        wh.Name as warehouseName,
        MAX(inv.CommodityCodeL1) as commodityCodeL1,
        MAX(inv.CommodityNameL1) as commodityNameL1,
        MAX(inv.CommodityCodeL2) as commodityCodeL2,
        MAX(inv.CommodityNameL2) as commodityNameL2,
        MAX(cat.Unit) as unit,
        CAST(
            CASE 
                WHEN SUM(inv.Quantity) = 0 THEN 0 
                ELSE SUM(inv.TotalAmount) / SUM(inv.Quantity) 
            END 
        as decimal(18,4)) as unitPrice,
        SUM(inv.Quantity) as quantity,
        SUM(inv.TotalAmount) as totalAmount
    from card.wh_Inventory inv
    join card.wh_CommodityTypeCategory cat 
        ON cat.CommodityTypeCategoryID = inv.commodityTypeCategoryID 
        AND cat.Deleted = 0
    join card.wh_Warehouse wh
        ON wh.WarehouseID = inv.WarehouseID
        AND wh.Deleted = 0
    WHERE inv.Deleted = 0
    AND inv.wareHouseID IN :warehouseIds
    AND inv.Quantity > 0
    AND inv.CreatedDTG <= DATEADD(DAY, 1, :endDate)
    AND inv.commodityTypeCategoryID IN :commodityTypeCategoryIds
    GROUP BY 
        inv.commodityTypeCategoryID,
        inv.wareHouseID,
        wh.Code,
        wh.Name
""", nativeQuery = true)
    List<IReportInventoryAccounting> getInventoryAccountingReport(
            @Param("warehouseIds") Collection<Integer> warehouseIds,
            @Param("commodityTypeCategoryIds") Collection<Integer> commodityTypeCategoryIds,
            @Param("endDate") LocalDate endDate
    );


    @Query(value = """
    SELECT DISTINCT inv.commodityTypeCategoryID 
    from card.wh_Inventory inv
    WHERE inv.Deleted = 0 
    AND inv.wareHouseID = :warehouseId
    AND inv.Quantity > 0
""", nativeQuery = true)
    List<Integer> findCommodityTypeCategoryIdsByWarehouseId(@Param("warehouseId") Integer warehouseId);

    @Query(value = """
    select
    	CommodityCodeL2,
    	CommodityNameL2,
    	SUM(Quantity) sumQuantity
    from
    	wh_Inventory wi
    where
    	Active = 1
    	and CommodityCodeL2 in (:codeThe)
        and wareHouseID in :warehouseIds
        and deleted = 0
        and CreatedDTG <= :dateTo
    GROUP BY CommodityCodeL2,CommodityNameL2
""",nativeQuery = true)
    List<IReportInventoryPrint> getListReportInventoryPrint(List<Long> warehouseIds, String dateTo,
                                                            List<String> codeThe);



}

