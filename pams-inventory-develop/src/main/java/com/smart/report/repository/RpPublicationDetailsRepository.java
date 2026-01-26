package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpWhPublicationDetail;
import com.smart.report.model.response.*;

import java.util.List;

@Repository
public interface RpPublicationDetailsRepository extends JpaRepository<RpWhPublicationDetail, Integer> {

    @Query(value = """
            select
            	COALESCE(atm.ReceivingUnit,
            	pos.ReceivingUnit) ReceivingUnit,
            	COALESCE(atm.CostReceivingUnitCode,
            	pos.CostReceivingUnitCode) CostReceivingUnitCode,
            	ISNULL(atm.billAtm,
            	0) billAtm,
            	ISNULL(pos.billPos,
            	0) billPos
            from
            	(
            	select
            		a.CostReceivingUnitCode,
            		a.ReceivingUnit,
            		sum(a.billAtm) billAtm
            	from
            		(
            		SELECT
            			code,
            			totalPublications billAtm,
            			CostReceivingUnitCode,
            			ReceivingUnit,
            			CommodityCodeL2,
                        warehouseId
            		FROM
            			card.wh_PublicationDetails
            	union
            		SELECT
            			code,
            			TotalUsedQuantity billAtm,
            			CostReceivingUnitCode,
            			ReceivingUnit,
            			CommodityCodeL2,
                        warehouseId
            		FROM
            			card.wh_DisposalUsageDetails wdud
                  	) a,
            		card.wh_DisposalUsageOrders o
            	where
            		a.code = o.code
            		and a.CommodityCodeL2 in (:codeHoaDonATM)
            		and o.status = 12
            		and o.createdDTG BETWEEN :startTime and :endTime
                    and a.warehouseId in :listWarehouseId
            	group by
            		a.CostReceivingUnitCode,
            		a.ReceivingUnit
                  	) atm
            FULL OUTER JOIN
                  (
            	select
            		a.CostReceivingUnitCode,
            		a.ReceivingUnit,
            		sum(a.billPos) billPos
            	from
            		(
            		SELECT
            			code,
            			totalPublications billPos,
            			CostReceivingUnitCode,
            			ReceivingUnit,
            			CommodityCodeL2,
                        warehouseId
            		FROM
            			card.wh_PublicationDetails
            	union
            		SELECT
            			code,
            			TotalUsedQuantity billPos,
            			CostReceivingUnitCode,
            			ReceivingUnit,
            			CommodityCodeL2,
                        warehouseId
            		FROM
            			card.wh_DisposalUsageDetails wdud
                  	) a,
            		card.wh_DisposalUsageOrders o
            	where
            		a.code = o.code
            		and a.CommodityCodeL2 in (:codeHoaDonPos)
            		and o.status = 12
            		and o.createdDTG BETWEEN :startTime and :endTime
                    and a.warehouseId in :listWarehouseId
            	group by
            		a.CostReceivingUnitCode,
            		a.ReceivingUnit
                  	) pos
                  	on
            	atm.CostReceivingUnitCode = pos.CostReceivingUnitCode

            """, nativeQuery = true)
    List<IExportReportDay> getListPublicationDetailReportDay(String startTime, String endTime, List<Long> listWarehouseId,
                                                             List<String> codeHoaDonATM, List<String> codeHoaDonPos);

    @Query(value = """
            select
            a.CostReceivingUnitCode,
            FORMAT(GETDATE(), 'yyyyMMdd') date,
            ISNULL(a.sumTotalAmount,
            0) sumTotalAmount,
            b.feecode,
            c.Description,
            a.glCode,
            a.warehouseName,
            a.warehouseCode
        from
            (
            select
                wdud.CostReceivingUnitCode,
                wdud.CommodityTypeCategoryID ,
                sum(wdud.TotalAmount) sumTotalAmount,
                ww.glCode,
                ww.name warehouseName,
                ww.code warehouseCode
            from
                card.wh_DisposalUsageDetails wdud,
                card.wh_DisposalUsageOrders wduo,
                card.wh_Warehouse ww
            where
                wduo.code = wdud.code
                and wdud.warehouseId = ww.warehouseId
                and wduo.status = 12
                and wduo.CreatedDTG BETWEEN :startTime and :endTime
                and wdud.warehouseId in :listWarehouseId
                and
                wdud.Code like 'XK%'
                and wdud.deleted = 0
            group by
                wdud.CostReceivingUnitCode,
                wdud.CommodityTypeCategoryID,
                ww.glCode,
                ww.name,
                ww.code
        ) a,
            card.wh_CommodityTypeCategory b,
            card.wh_Common_Card c
        where
            a.CommodityTypeCategoryID = b.CommodityTypeCategoryID
            and b.Department = c.commoncode
        Union
        select
            a.CostReceivingUnitCode,
            FORMAT(GETDATE(), 'yyyyMMdd') date,
            ISNULL(a.sumTotalAmount,
            0) sumTotalAmount,
            b.feecode,
            c.Description,
            a.glCode,
            a.warehouseName,
            a.warehouseCode
        from
            (
            select
                wpd.CostReceivingUnitCode,
                wpd.ParentCommodityCodeL2,
                sum(wpd.TotalAmount) sumTotalAmount,
                ww.glCode,
                ww.name warehouseName,
                ww.code warehouseCode
            from
                card.wh_PublicationDetails wpd,
                card.wh_DisposalUsageOrders wduo,
                card.wh_Warehouse ww
            where
                wduo.orderId = wpd.orderId
                and wpd.warehouseId = ww.warehouseId
                and wduo.status = 12
                and wduo.CreatedDTG BETWEEN :startTime and :endTime
                and wpd.warehouseId in :listWarehouseId
            group by
                wpd.CostReceivingUnitCode,
                wpd.ParentCommodityCodeL2,
                ww.glCode,
                ww.name,
                ww.code
        ) a,
            card.wh_CommodityTypeCategory b,
            card.wh_Common_Card c
        where
            a.ParentCommodityCodeL2 = b.Code
            and b.Department = c.commonCode
""",nativeQuery = true)
    List<IExportReportDay2> getListReportDay2(String startTime, String endTime, List<Long> listWarehouseId);

    @Query(value = """
            WITH DateRange AS (
                SELECT 
                    CAST(:startTime AS DATE) AS StartDate,
                    DATEADD(DAY, 1, CAST(:endTime AS DATE)) AS EndDate
            ),
            -- Gộp tất cả DisposalUsageDetails thành 1 query với PIVOT logic
            DisposalData AS (
                SELECT 
                    wpd.CommodityCodeL2,
                    wpd.warehouseId,
                    CAST(SUM(CASE WHEN wpd.Content = 'CM015.004' THEN wpd.TotalUsedQuantity ELSE 0 END) AS BIGINT) AS DefectiveMaterial,
                    CAST(SUM(CASE WHEN wpd.Content = 'CM015.005' THEN wpd.TotalUsedQuantity ELSE 0 END) AS BIGINT) AS DamagedPrint,
                    CAST(SUM(CASE WHEN wpd.Content = 'CM015.006' THEN wpd.TotalUsedQuantity ELSE 0 END) AS BIGINT) AS TestLiveUatMaterial
                FROM card.wh_DisposalUsageDetails wpd
                INNER JOIN card.wh_DisposalUsageOrders o 
                    ON wpd.code = o.code
                    AND o.status = 12
                    AND o.Deleted = 0
                    AND o.code LIKE 'XK%'
                    AND o.CreatedDTG >= (SELECT StartDate FROM DateRange)
                    AND o.CreatedDTG < (SELECT EndDate FROM DateRange)
                WHERE wpd.Content IN ('CM015.004', 'CM015.005', 'CM015.006')
                  AND wpd.warehouseId IN (:warehouseId)
                  AND wpd.Deleted = 0
                GROUP BY wpd.CommodityCodeL2, wpd.warehouseId
            ),
            -- Gộp tất cả PublicationDetails thành 1 query với PIVOT logic
            PublicationData AS (
                SELECT 
                    p.CommodityCodeL2,
                    p.warehouseId,
                    CAST(SUM(CASE WHEN p.ReasonUsing = 'CM017.001' THEN p.totalPublications ELSE 0 END) AS BIGINT) AS DamagedDuringPackaging,
                    CAST(SUM(CASE WHEN p.ReasonUsing = 'CM017.002' THEN p.totalPublications ELSE 0 END) AS BIGINT) AS DesignChanges,
                    CAST(SUM(CASE WHEN p.ReasonUsing = 'CM017.003' THEN p.totalPublications ELSE 0 END) AS BIGINT) AS Others
                FROM card.wh_PublicationDetails p
                INNER JOIN card.wh_DisposalUsageOrders o 
                    ON p.code = o.code
                    AND o.status = 12
                    AND o.Deleted = 0
                    AND o.code LIKE 'XK%'
                    AND o.CreatedDTG >= (SELECT StartDate FROM DateRange)
                    AND o.CreatedDTG < (SELECT EndDate FROM DateRange)
                WHERE p.ReasonUsing IN ('CM017.001', 'CM017.002', 'CM017.003')
                  AND p.warehouseId IN (:warehouseId)
                  AND p.Deleted = 0
                GROUP BY p.CommodityCodeL2, p.warehouseId
            ),
            -- Lấy danh sách commodity duy nhất (thay thế UNION)
            AllCommodities AS (
                SELECT DISTINCT 
                    CommodityCodeL2, 
                    warehouseId
                FROM (
                    SELECT CommodityCodeL2, warehouseId FROM DisposalData
                    UNION ALL
                    SELECT CommodityCodeL2, warehouseId FROM PublicationData
                ) t
            )
            -- Query chính
            SELECT 
                ww.code AS WarehouseCode,
                ww.name AS WarehouseName,
                ac.CommodityCodeL2,
                wctc.Name AS CommodityNameL2,
                wctc.ParentID AS ParentID,
                ISNULL(dd.DefectiveMaterial, 0) AS DefectiveMaterial,
                ISNULL(dd.DamagedPrint, 0) AS DamagedPrint,
                ISNULL(dd.TestLiveUatMaterial, 0) AS TestLiveUatMaterial,
                ISNULL(pd.DamagedDuringPackaging, 0) AS DamagedDuringPackaging,
                ISNULL(pd.DesignChanges, 0) AS DesignChanges,
                ISNULL(pd.Others, 0) AS Others,
                ISNULL(dd.DefectiveMaterial, 0) + 
                ISNULL(dd.DamagedPrint, 0) + 
                ISNULL(dd.TestLiveUatMaterial, 0) + 
                ISNULL(pd.DamagedDuringPackaging, 0) + 
                ISNULL(pd.DesignChanges, 0) + 
                ISNULL(pd.Others, 0) AS Total
            FROM AllCommodities ac
            INNER JOIN card.wh_Warehouse ww 
                ON ac.warehouseId = ww.WarehouseID
            LEFT JOIN card.wh_CommodityTypeCategory wctc 
                ON ac.CommodityCodeL2 = wctc.code
            LEFT JOIN DisposalData dd 
                ON ac.CommodityCodeL2 = dd.CommodityCodeL2 
                AND ac.warehouseId = dd.warehouseId
            LEFT JOIN PublicationData pd 
                ON ac.CommodityCodeL2 = pd.CommodityCodeL2 
                AND ac.warehouseId = pd.warehouseId
            WHERE (
                ISNULL(dd.DefectiveMaterial, 0) + 
                ISNULL(dd.DamagedPrint, 0) + 
                ISNULL(dd.TestLiveUatMaterial, 0) + 
                ISNULL(pd.DamagedDuringPackaging, 0) + 
                ISNULL(pd.DesignChanges, 0) + 
                ISNULL(pd.Others, 0)
            ) > 0
            ORDER BY ww.code, ac.CommodityCodeL2;
""",nativeQuery = true)
    List<IExportCardErrorPrint> getReportCardErrorPrint(List<Long> warehouseId,String startTime, String endTime);

}
