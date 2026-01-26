package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpAssignmentProduct;
import com.smart.report.model.response.IWarehouseReceiveReportResponse;

import java.util.List;

@Repository
public interface RpAssignmentProductRepository extends JpaRepository<RpAssignmentProduct, Integer> {

    @Query(value = """
            select card.wh_Inventory.CommodityCodeL1 as commodityCode1,
                   card.wh_CommodityTypeCategory.BreadCrumbName as commodityName1,
                   card.wh_Inventory.CommodityCodeL2 as commodityCode2,
                   card.wh_Inventory.CommodityNameL2 as commodityName2,
                   card.wh_CommodityTypeCategory.NameCardPortal as nameCardPortal,
                   card.wh_GoodsReceiptNote.Code as goodReceiptNoteCode,
                   card.wh_Inventory.CreatedDTG as goodReceiptNoteUpdatedDTG,
                   card.wh_CommodityTypeCategory.Unit as categoryUnit,
                   card.wh_GoodsReceiptNoteDetail.UnitPriceReceived as unitPriceReceived,
                   card.wh_GoodsReceiptNoteDetail.QuantityReceived as quantityReceived
            from card.wh_Inventory
            join card.wh_GoodsReceiptNoteDetail on  card.wh_Inventory.GoodsReceiptNoteDetailID = card.wh_GoodsReceiptNoteDetail.GoodsReceiptNoteDetailID
            join card.wh_GoodsReceiptNote on card.wh_GoodsReceiptNoteDetail.GoodsReceiptNoteID = card.wh_GoodsReceiptNote.GoodsReceiptNoteID
            join card.wh_CommodityTypeCategory on card.wh_Inventory.commodityTypeCategoryID = card.wh_CommodityTypeCategory.CommodityTypeCategoryID
            where card.wh_GoodsReceiptNote.Status = 12
            and card.wh_Inventory.Active = 1
            and card.wh_Inventory.wareHouseID IN :warehouseId
            and card.wh_Inventory.Deleted =0
            and card.wh_GoodsReceiptNote.CreatedDTG BETWEEN :startDate AND DATEADD(SECOND, -1, DATEADD(DAY, 1, :endDate))
            and (card.wh_Inventory.CommodityTypeCategoryIDL2 IN :commodityTypes);
                          """, nativeQuery = true)
    List<IWarehouseReceiveReportResponse> reportExportWareHouse(@Param("warehouseId") List<Integer> warehouseId,
                                                                @Param("commodityTypes") List<Integer> commodityTypes,
                                                                @Param("startDate") String startDate,
                                                                @Param("endDate") String endDate);
}
