package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpWarehouse;
import com.smart.report.model.response.IReportWorkpieceResponse;

import java.util.Collection;
import java.util.List;

@Repository
public interface RpWarehouseRepository extends JpaRepository<RpWarehouse, Integer> {

    Collection<RpWarehouse> findAllByDeleted(Integer deleted);

    @Query(value = """
            SELECT
                wh.Code AS warehouseCode,
                wh.Name AS warehouseName,
                wh.WarehouseManagerID AS managerId,
                SUM(wI.Quantity) AS sumQuantity,
                SUM(wI.Quantity * wI.UnitPrice) AS totalValue,
                CASE
                    WHEN SUM(wI.Quantity) > 0 THEN SUM(wI.Quantity * wI.UnitPrice) / SUM(wI.Quantity)
                    END AS avgUnitPricePerQuantity
            FROM card.wh_Warehouse wh
                     INNER JOIN card.wh_Inventory wI
                                ON wh.WarehouseID = wI.wareHouseID AND wI.Deleted = 0
                     INNER JOIN card.wh_CommodityTypeCategory wCTC
                                ON wI.CommodityTypeCategoryID = wCTC.CommodityTypeCategoryID AND wCTC.Deleted = 0
            WHERE
                wh.Deleted = 0
              AND (:commodityTypeCategoryId IS NULL OR wI.CommodityTypeCategoryIDL2 = :commodityTypeCategoryId)
              AND (wI.wareHouseID IN :warehouseIds)
              AND (wI.CreatedDTG < DATEADD(SECOND, -1, DATEADD(DAY, 1, :endDate)))
            GROUP BY
                wh.Code,
                wh.Name,
                wh.WarehouseManagerID
            """, nativeQuery = true)
    List<IReportWorkpieceResponse> reportWorkpiece(@Param("warehouseIds") List<Integer> warehouseIds,
                                                   @Param("commodityTypeCategoryId") Integer commodityTypeCategoryId,
                                                   @Param("endDate") String endDate);

    List<RpWarehouse> findAllByWarehouseIdInAndDeleted(List<Integer> warehouseId, Integer deleted);

}
