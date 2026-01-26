package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpTransferOrder;
import com.smart.report.model.response.IMaterialExportReport;

import java.util.List;

@Repository
public interface RpTransferOrderRepository extends JpaRepository<RpTransferOrder, Integer> {
    @Query(value = """
            SELECT wCTC.BreadCrumbCode            AS commodityTypeCodeL1,
                                   MAX(wCTC.BreadCrumbName)        AS commodityTypeNameL1,
                                   wCTC.Code                   AS commodityTypeCodeL2,
                                   MAX(wCTC.Name)              AS commodityTypeNameL2,
                                   wCTC.NameCardPortal         AS nameCardPortal,
                                   ord.Code                    AS orderCode,
                                   MAX(ord.CreatedDTG)         AS orderDate,
                                   MAX(wCTC.Unit)              AS commodityUnit,
                                   wI.UnitPrice                AS commodityUnitPrice,
                                   SUM(wTD.DCQuantityTransfer) AS quantityTransfer,
                                   wW.Name AS warehouseName
                            FROM card.wh_DCTransferOrders ord
                                     JOIN card.wh_DCTransferDetails wTD
                                          ON ord.DCTransferOrderID = wTD.DCTransferOrderID
                                              AND wTD.Deleted = 0
                                     JOIN card.wh_CommodityTypeCategory wCTC
                                          ON wTD.CommodityCodeL2 = wCTC.Code
                                              AND wCTC.Deleted = 0
                                     JOIN card.wh_Inventory wI
                                          ON wTD.InventoryId = wI.inventoryId
                                              AND wI.Deleted = 0
									 JOIN card.wh_Warehouse wW ON wTD.ToWarehouseId = wW.WarehouseID
                            WHERE ord.Status = 12
                              AND ord.FromWarehouseID IN (:warehouseId)
                              AND ord.CreatedDTG >= CAST(:startDate AS DATE)
                              AND ord.CreatedDTG < DATEADD(DAY, 1, CAST(:endDate AS DATE))
                              AND wCTC.CommodityTypeCategoryID IN :commodityTypes
                            GROUP BY wCTC.Code, ord.Code, wI.UnitPrice, wCTC.BreadCrumbCode, wCTC.NameCardPortal, wW.Name;
    """, nativeQuery = true)
    List<IMaterialExportReport> reportMaterialTransfer(@Param("warehouseId") List<Integer> warehouseId,
                                                       @Param("commodityTypes") List<Integer> commodityTypes,
                                                       @Param("startDate") String startDate,
                                                       @Param("endDate") String endDate);

    @Query(value = """
            SELECT wCTC.BreadCrumbCode            AS commodityTypeCodeL1,
                           MAX(wCTC.BreadCrumbName)        AS commodityTypeNameL1,
                           wCTC.Code                   AS commodityTypeCodeL2,
                           MAX(wCTC.Name)              AS commodityTypeNameL2,
                           wCTC.NameCardPortal         AS nameCardPortal,
                           ord.Code                    AS orderCode,
                           MAX(ord.CreatedDTG)         AS orderDate,
                           MAX(wCTC.Unit)              AS commodityUnit,
                           wI.UnitPrice                AS commodityUnitPrice,
                           SUM(ISNULL(wTD.DCQuantityTransfer,0) *
                            ISNULL(wTDP.Ratio,1)) AS quantityTransfer,
                            wW.Name AS warehouseName
                    FROM card.wh_DCTransferOrders ord
                             JOIN card.wh_DCTransferDetails wTD
                                  ON ord.DCTransferOrderID = wTD.DCTransferOrderID
                                      AND wTD.Deleted = 0
                             JOIN card.wh_DcTransferDetailsPublication wTDP ON wTD.DCTransferDetailsID = wTDP.DCTransferDetailsId
                             JOIN card.wh_CommodityTypeCategory wCTC
                                  ON wTDP.CommondityCode52 = wCTC.Code
                                      AND wCTC.Deleted = 0
                             JOIN card.wh_Inventory wI
                                  ON wTDP.IdPublication = wI.inventoryId
                                      AND wI.Deleted = 0
							 JOIN card.wh_Warehouse wW ON wTD.ToWarehouseId = wW.WarehouseID
                            WHERE ord.Status = 12
                              AND ord.FromWarehouseID IN (:warehouseId)
                              AND ord.CreatedDTG >= CAST(:startDate AS DATE)
                              AND ord.CreatedDTG < DATEADD(DAY, 1, CAST(:endDate AS DATE))
                              AND wCTC.CommodityTypeCategoryID IN :commodityTypes
                            GROUP BY wCTC.Code, ord.Code, wI.UnitPrice, wCTC.BreadCrumbCode, wCTC.NameCardPortal, wW.Name;
    """, nativeQuery = true)
    List<IMaterialExportReport> reportMaterialTransferPublication(@Param("warehouseId") List<Integer> warehouseId,
                                                       @Param("commodityTypes") List<Integer> commodityTypes,
                                                       @Param("startDate") String startDate,
                                                       @Param("endDate") String endDate);

    @Query(value = """
            SELECT wCTC.BreadCrumbCode            AS commodityTypeCodeL1,
            			MAX(wCTC.BreadCrumbName)        AS commodityTypeNameL1,
            			wCTC.Code                   AS commodityTypeCodeL2,
            			MAX(wCTC.Name)              AS commodityTypeNameL2,
            			wCTC.NameCardPortal         AS nameCardPortal,
            			ord.Code                    AS orderCode,
            			MAX(ord.CreatedDTG)         AS orderDate,
            			MAX(wCTC.Unit)              AS commodityUnit,
            			wI.UnitPrice                AS commodityUnitPrice,
            			SUM(detail.TotalUsedQuantity) AS quantityTransfer,
            			wW.Name AS warehouseName
            	FROM card.wh_DisposalUsageOrders ord
            				JOIN card.wh_DisposalUsageDetails detail
            					ON ord.Code = detail.Code
            						AND detail.Deleted = 0 AND detail.WarehouseID IN (:warehouseId)
            				JOIN card.wh_CommodityTypeCategory wCTC
            					ON detail.CommodityCodeL2 = wCTC.Code
            						AND wCTC.Deleted = 0
            				JOIN card.wh_Inventory wI
            					ON detail.InventoryId = wI.inventoryId
            						AND wI.Deleted = 0
            				JOIN card.wh_Warehouse wW ON detail.WarehouseID = wW.WarehouseID
                            WHERE ord.Status = 12
                              AND ord.CreatedDTG >= CAST(:startDate AS DATE)
                              AND ord.CreatedDTG < DATEADD(DAY, 1, CAST(:endDate AS DATE))
                              AND wCTC.CommodityTypeCategoryID IN :commodityTypes
                            GROUP BY wCTC.Code, ord.Code, wI.UnitPrice, wCTC.BreadCrumbCode, wCTC.NameCardPortal, wW.Name;
    """, nativeQuery = true)
    List<IMaterialExportReport> reportMaterialDisposalUsage(@Param("warehouseId") List<Integer> warehouseId,
                                                                  @Param("commodityTypes") List<Integer> commodityTypes,
                                                                  @Param("startDate") String startDate,
                                                                  @Param("endDate") String endDate);

    @Query(value = """
            SELECT wCTC.BreadCrumbCode            AS commodityTypeCodeL1,
            			MAX(wCTC.BreadCrumbName)        AS commodityTypeNameL1,
            			wCTC.Code                   AS commodityTypeCodeL2,
            			MAX(wCTC.Name)              AS commodityTypeNameL2,
            			wCTC.NameCardPortal         AS nameCardPortal,
            			ord.Code                    AS orderCode,
            			MAX(ord.CreatedDTG)         AS orderDate,
            			MAX(wCTC.Unit)              AS commodityUnit,
            			wI.UnitPrice                AS commodityUnitPrice,
               			SUM(ISNULL(wTD.DCQuantityTransfer,0) *
               				ISNULL(wTDP.Ratio,1)) AS quantityTransfer,
            			wW.Name AS warehouseName
            	FROM card.wh_DisposalUsageOrders ord
            				JOIN card.wh_DisposalUsageDetails detail
            					ON ord.Code = detail.Code
            						AND detail.Deleted = 0 AND detail.WarehouseID IN (:warehouseId)
            				JOIN card.wh_DCTransferDetails wTD
                                ON detail.DCTransferDetailsID = wTD.DCTransferDetailsID
                                    AND wTD.Deleted = 0
                            JOIN card.wh_DcTransferDetailsPublication wTDP ON wTD.DCTransferDetailsID = wTDP.DCTransferDetailsId
                            JOIN card.wh_CommodityTypeCategory wCTC
                                ON wTDP.CommondityCode52 = wCTC.Code
                                    AND wCTC.Deleted = 0
                            JOIN card.wh_Inventory wI
                                ON wTDP.IdPublication = wI.inventoryId
                                    AND wI.Deleted = 0
            				JOIN card.wh_Warehouse wW ON detail.WarehouseID = wW.WarehouseID
                            WHERE ord.Status = 12
                              AND ord.CreatedDTG >= CAST(:startDate AS DATE)
                              AND ord.CreatedDTG < DATEADD(DAY, 1, CAST(:endDate AS DATE))
                              AND wCTC.CommodityTypeCategoryID IN :commodityTypes
                            GROUP BY wCTC.Code, ord.Code, wI.UnitPrice, wCTC.BreadCrumbCode, wCTC.NameCardPortal, wW.Name;
    """, nativeQuery = true)
    List<IMaterialExportReport> reportMaterialDisposalUsagePublication(@Param("warehouseId") List<Integer> warehouseId,
                                                            @Param("commodityTypes") List<Integer> commodityTypes,
                                                            @Param("startDate") String startDate,
                                                            @Param("endDate") String endDate);
}
