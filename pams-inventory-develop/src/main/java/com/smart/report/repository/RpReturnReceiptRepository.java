package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpReturnReceipt;
import com.smart.report.model.response.IReportReturnResponse;

import java.util.List;

@Repository
public interface RpReturnReceiptRepository extends JpaRepository<RpReturnReceipt, Integer> {

    @Query(value = """
            WITH LatestReturnReceipt AS (SELECT
            							rt.ReturnReceiptDetailID
            							--MAX(rr.CreatedDTG) AS MaxReturnCreatedDTG
            							FROM card.wh_ReturnReceipt rr
            								JOIN card.wh_ReturnReceiptDetail rt ON rt.ReturnReceiptID = rr.ReturnReceiptID
            								JOIN card.wh_Warehouse ww ON (rt.GLCode) = (ww.GLCode)
            							WHERE rr.Status = 12
            							AND rr.Deleted = 0
            							AND rt.Deleted = 0
            							AND rt.CommodityTypeCategoryID IN (:commodityTypes)
            							AND rr.CreatedDTG >= CAST(:startDate AS DATE)
            							AND rr.CreatedDTG < DATEADD(DAY, 1, CAST(:endDate AS DATE))
            							AND ww.WarehouseID IN (:warehouseId))
                                        SELECT
            								ct2.BreadCrumbCode          AS commodityTypeLevel1Code,
                                            ct2.BreadCrumbName           AS commodityTypeLevel1Name,
                                            ct2.Code          AS commodityTypeLevel2Code,
                                            ct2.Name          AS commodityTypeLevel2Name,
                                            ct2.NameCardPortal AS nameCardPortal,
            								do.Code           AS closestOrderCode,
                                            do.CreatedDTG     AS closestOrderUpdatedDTG,
            								ct2.Unit          AS commodityUnit,
            								rt.UnitPrice      AS closestOrderUnitPrice,
            								rt.QuantityReturn AS quantityReturn,
                                            rt.Price          AS price
                                        FROM	LatestReturnReceipt lrr
                                        JOIN card.wh_ReturnReceiptDetail rt ON rt.ReturnReceiptDetailID = lrr.ReturnReceiptDetailID
                                        JOIN card.wh_CommodityTypeCategory ct2 ON ct2.CommodityTypeCategoryID = rt.CommodityTypeCategoryID                               
                                        LEFT JOIN card.wh_DisposalUsageDetails dt ON dt.OrderID = rt.DisposalUsageDetailsId AND dt.Deleted = 0
                                        LEFT JOIN card.wh_DisposalUsageOrders do ON do.Code = dt.Code AND do.Deleted = 0
          """, nativeQuery = true)
    List<IReportReturnResponse> returnReceiptReport(@Param("warehouseId") List<Integer> warehouseId,
                                                    @Param("commodityTypes") List<Integer> commodityTypes,
                                                    @Param("startDate") String startDate,
                                                    @Param("endDate") String endDate);
}
