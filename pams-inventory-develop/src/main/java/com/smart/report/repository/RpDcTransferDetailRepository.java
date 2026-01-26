package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpDCTransferDetail;
import com.smart.report.model.response.BCTHNXTReport;
import com.smart.report.model.response.ErrorMonthlyReport;

import java.util.List;

@Repository
public interface RpDcTransferDetailRepository extends JpaRepository<RpDCTransferDetail, Integer> {

    //huydq 27_07_25_commit2_begin
//    @Query(value = """
//
//            SELECT cg.CommonName                    AS productType,                 -- Loại sản phẩm
//           d.CommodityNameL2                AS cardTemplateName,            -- Tên phôi thẻ
//           m.CommonName                     AS material,                    -- Chất liệu
//           COALESCE(SUM(CASE
//                            WHEN i.CreatedDTG < CONVERT(DATETIME, :startDate, 103) AND i.active = 1
//                                THEN i.Quantity - i.exportquantity
//                            ELSE 0 END), 0) AS beginningInventory,          -- Dư đầu kỳ
//           COALESCE(SUM(CASE
//                            WHEN g.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate, 103)
//                                     AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//                                AND gn.Status = 12 THEN g.QuantityReceived
//                            WHEN rr.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate, 103)
//                                     AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//                                AND rr.Status = 12 AND rr.Deleted = 0 THEN rt.QuantityReturn
//                            ELSE 0 END), 0) AS quantityInStock,             -- SL nhập kho
//           COALESCE(SUM(CASE
//                            WHEN o.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate, 103)
//                                     AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//                                AND o.Status = 12 THEN d.DCQuantityTransfer
//                            ELSE 0 END), 0) AS quantityPrintedSuccessfully, -- SL xuất in thành công
//           COALESCE(SUM(CASE
//                            WHEN o.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate, 103)
//                                     AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//                                AND o.Error = 1 AND o.Status = 12 THEN d.DCQuantityTransfer
//                            ELSE 0 END), 0) AS quantityWithErrors,          -- SL lỗi
//           COALESCE(
//                   SUM(CASE
//                           WHEN i.CreatedDTG < CONVERT(DATETIME, :startDate, 103) AND i.active = 1
//                               THEN i.Quantity - i.exportquantity
//                           ELSE 0 END) + -- Dư đầu kỳ
//                   SUM(CASE
//                           WHEN g.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate, 103)
//                                    AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//                               AND gn.Status = 12 THEN g.QuantityReceived
//                           WHEN rr.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate, 103)
//                                    AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//                               AND rr.Status = 12 AND rr.Deleted = 0 THEN rt.QuantityReturn
//                           ELSE 0 END) - -- SL nhập kho
//                   SUM(CASE
//                           WHEN o.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate, 103)
//                                    AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//                               AND o.Status = 12 THEN d.DCQuantityTransfer
//                           ELSE 0 END) - -- SL xuất in thành công
//                   SUM(CASE
//                           WHEN o.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate, 103)
//                                    AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//                               AND o.Error = 1 AND o.Status = 12 THEN d.DCQuantityTransfer
//                           ELSE 0 END), -- SL lỗi
//                   0)                       AS remainingInventory           -- SL tồn kho
//    from card.wh_DCTransferDetails d
//             INNER join card.wh_DCTransferOrders o ON d.DCTransferOrderID = o.DCTransferOrderID
//             LEFT join card.wh_CommodityTypeCategory c ON d.CommodityCodeL2 = c.Code
//             LEFT join card.wh_Common_Card cg ON c.CardGroup = cg.CommonCode
//             LEFT join card.wh_Common_Card m ON c.Material = m.CommonCode
//             LEFT join card.wh_Inventory i ON i.CommodityCodeL2 = c.Code
//        AND i.WareHouseID = d.ToWarehouseID
//             LEFT join card.wh_GoodsReceiptNoteDetail g ON g.GoodsReceiptNoteDetailID = i.GoodsReceiptNoteDetailID
//             LEFT join card.wh_GoodsReceiptNote gn ON g.GoodsReceiptNoteID = gn.GoodsReceiptNoteID
//             LEFT join card.wh_Warehouse wh ON wh.WarehouseID = i.WareHouseID
//             LEFT join card.wh_ReturnReceiptDetail rt ON rt.ReceivingGLCode = wh.GLCode
//             LEFT join card.wh_ReturnReceipt rr ON rr.ReturnReceiptID = rt.ReturnReceiptID
//    WHERE d.ToWarehouseID IN (:warehouseId)
//      AND o.Deleted = 0
//      AND o.CreatedDTG >= CONVERT(DATETIME, :startDate, 103)
//      AND o.CreatedDTG <= DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
//      AND c.Material LIKE 'CM007%'
//      AND (:cardGroup IS NULL OR c.CardGroup = :cardGroup)
//      AND (:commodityCodeL2 IS NULL OR d.CommodityCodeL2 = :commodityCodeL2)
//    GROUP BY cg.CommonName,
//             d.CommodityNameL2,
//             m.CommonName
//    """, nativeQuery = true)
    @Query(value = """
                WITH DateRange AS (
                    SELECT\s
                        CONVERT(DATETIME, :startDate, 103) AS StartDate,
                        DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103))) AS EndDate
                ),
                -- Lấy thông tin cơ bản về commodity (chỉ JOIN 1 lần)
                CommodityInfo AS (
                    SELECT DISTINCT
                        c.Code,
                        cg.CommonName AS productType,
                        c.Name AS cardTemplateName,
                        c.NameCardPortal AS nameCardPortal,
                        m.CommonName AS material
                    FROM card.wh_CommodityTypeCategory c
                    LEFT JOIN card.wh_Common_Card cg ON c.CardGroup = cg.CommonCode
                    LEFT JOIN card.wh_Common_Card m ON c.Material = m.CommonCode
                    WHERE c.Material LIKE 'CM007%'
                      AND (:cardGroup IS NULL OR c.CardGroup = :cardGroup)
                ),
                -- Tính tồn đầu kỳ (tách riêng để tối ưu)
                BeginningInventory AS (
                    SELECT\s
                        i.CommodityCodeL2,
                        CAST(SUM(i.Quantity - i.exportquantity) AS BIGINT) AS beginQty
                    FROM card.wh_Inventory i
                    WHERE i.WareHouseID IN (:warehouseId)
                      AND i.active = 1
                      AND i.CreatedDTG < (SELECT StartDate FROM DateRange)
                      AND EXISTS (SELECT 1 FROM CommodityInfo ci WHERE ci.Code = i.CommodityCodeL2)
                    GROUP BY i.CommodityCodeL2
                ),
                -- Tính nhập kho từ phiếu nhập (tách riêng)
                GoodsReceipt AS (
                    SELECT\s
                        i.CommodityCodeL2,
                        CAST(SUM(g.QuantityReceived) AS BIGINT) AS inStockQty
                    FROM card.wh_Inventory i
                    INNER JOIN card.wh_GoodsReceiptNoteDetail g\s
                        ON g.GoodsReceiptNoteDetailID = i.GoodsReceiptNoteDetailID
                    INNER JOIN card.wh_GoodsReceiptNote gn\s
                        ON g.GoodsReceiptNoteID = gn.GoodsReceiptNoteID
                        AND gn.Status = 12
                        AND gn.CreatedDTG BETWEEN (SELECT StartDate FROM DateRange)\s
                                              AND (SELECT EndDate FROM DateRange)
                    WHERE i.WareHouseID IN (:warehouseId)
                      AND EXISTS (SELECT 1 FROM CommodityInfo ci WHERE ci.Code = i.CommodityCodeL2)
                    GROUP BY i.CommodityCodeL2
                ),
                -- Tính nhập kho từ phiếu trả (tách riêng)
                ReturnReceipt AS (
                    SELECT\s
                        i.CommodityCodeL2,
                        CAST(SUM(rt.QuantityReturn) AS BIGINT) AS returnQty
                    FROM card.wh_Inventory i
                    INNER JOIN card.wh_Warehouse wh ON wh.WarehouseID = i.WareHouseID
                    INNER JOIN card.wh_ReturnReceiptDetail rt ON rt.ReceivingGLCode = wh.GLCode
                    INNER JOIN card.wh_ReturnReceipt rr\s
                        ON rr.ReturnReceiptID = rt.ReturnReceiptID
                        AND rr.Status = 12\s
                        AND rr.Deleted = 0
                        AND rr.CreatedDTG BETWEEN (SELECT StartDate FROM DateRange)\s
                                              AND (SELECT EndDate FROM DateRange)
                    WHERE i.WareHouseID IN (:warehouseId)
                      AND EXISTS (SELECT 1 FROM CommodityInfo ci WHERE ci.Code = i.CommodityCodeL2)
                    GROUP BY i.CommodityCodeL2
                ),
                -- Tính xuất kho (tách riêng, chỉ JOIN với bảng cần thiết)
                TransferOrders AS (
                    SELECT\s
                        d.CommodityCodeL2,
                        CAST(SUM(CASE WHEN o.Error = 0 THEN d.DCQuantityTransfer ELSE 0 END) AS BIGINT) AS printedQty,
                        CAST(SUM(CASE WHEN o.Error = 1 THEN d.DCQuantityTransfer ELSE 0 END) AS BIGINT) AS errorQty
                    FROM card.wh_DCTransferDetails d
                    INNER JOIN card.wh_DCTransferOrders o\s
                        ON d.DCTransferOrderID = o.DCTransferOrderID
                    WHERE o.Deleted = 0
                      AND o.Status = 12
                      AND o.CreatedDTG BETWEEN (SELECT StartDate FROM DateRange)\s
                                           AND (SELECT EndDate FROM DateRange)
                      AND d.ToWarehouseID IN (:warehouseId)
                      AND (:commodityCodeL2 IS NULL OR d.CommodityCodeL2 = :commodityCodeL2)
                      AND EXISTS (SELECT 1 FROM CommodityInfo ci WHERE ci.Code = d.CommodityCodeL2)
                    GROUP BY d.CommodityCodeL2
                )
                -- Gộp tất cả kết quả lại
                SELECT\s
                    ci.productType,
                    ci.cardTemplateName,
                    ci.nameCardPortal,
                    ci.material,
                    ISNULL(bi.beginQty, 0) AS beginningInventory,
                    ISNULL(gr.inStockQty, 0) + ISNULL(rr.returnQty, 0) AS quantityInStock,
                    ISNULL(t.printedQty, 0) AS quantityPrintedSuccessfully,
                    ISNULL(t.errorQty, 0) AS quantityWithErrors,
                    ISNULL(bi.beginQty, 0) +\s
                    ISNULL(gr.inStockQty, 0) +\s
                    ISNULL(rr.returnQty, 0) -\s
                    ISNULL(t.printedQty, 0) -\s
                    ISNULL(t.errorQty, 0) AS remainingInventory
                FROM CommodityInfo ci
                LEFT JOIN BeginningInventory bi ON ci.Code = bi.CommodityCodeL2
                LEFT JOIN GoodsReceipt gr ON ci.Code = gr.CommodityCodeL2
                LEFT JOIN ReturnReceipt rr ON ci.Code = rr.CommodityCodeL2
                LEFT JOIN TransferOrders t ON ci.Code = t.CommodityCodeL2
                WHERE ci.productType IS NOT NULL
                  AND (:commodityCodeL2 IS NULL OR ci.Code = :commodityCodeL2)
                ORDER BY ci.productType, ci.cardTemplateName;
    """, nativeQuery = true)
    List<BCTHNXTReport> getBCTHNXTReport(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("warehouseId") List<Long> warehouseId,
            @Param("cardGroup") String cardGroup,
            @Param("commodityCodeL2") String commodityCodeL2
    );
    @Query(value = """
        SELECT ct.Name                                                                            AS name,
               SUM(CASE WHEN do.transferBase = 'CM002.005' THEN dt.DCQuantityTransfer ELSE 0 END) AS errorQuantity1,
               SUM(CASE WHEN do.transferBase = 'CM002.006' THEN dt.DCQuantityTransfer ELSE 0 END) AS errorQuantity2,
               SUM(CASE WHEN do.transferBase = 'CM002.007' THEN dt.DCQuantityTransfer ELSE 0 END) AS errorQuantity3
        from card.wh_CommodityTypeCategory ct
                 LEFT join card.wh_DCTransferDetails dt ON ct.Code = dt.CommodityCodeL2 AND dt.Deleted = 0
                 LEFT join card.wh_DCTransferOrders do ON do.DCTransferOrderID = dt.DCTransferOrderID
            AND do.Status = 12 AND do.Error = 1 AND do.FromWarehouseID = :warehouseId AND do.Deleted = 0
        WHERE ct.Level = 3
          AND ct.Deleted = 0
          AND ct.Code = :commodityCodeL2
          AND do.CreatedDTG BETWEEN CONVERT(DATETIME, :startDate ,103) AND DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))
        GROUP BY ct.Name
    """, nativeQuery = true)
    List<ErrorMonthlyReport> getErrorMonthlyReport(
            @Param("warehouseId") Integer warehouseId,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("commodityCodeL2") String commodityCodeL2
    );
    //huydq 27_07_25_commit2_end
}