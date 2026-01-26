package com.smart.disposal_usage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import com.smart.disposal_usage.model.dto.IExportWarehouseDTO;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageDetails;

import java.time.LocalDateTime;
import java.util.List;

public interface DisposalDisposalUsageDetailsRepository
        extends JpaRepository<DisposalWhDisposalUsageDetails, Long>,
        JpaSpecificationExecutor<DisposalWhDisposalUsageDetails> {

    List<DisposalWhDisposalUsageDetails> findAllByCode( String code);


    //huydq - SSV - 05/05 - fix bug pentest - begin
    @Query("SELECT d from DisposalWhDisposalUsageDetails d where d.code = :code and d.deleted = :deleted")
    List<DisposalWhDisposalUsageDetails> findDetailByCodeAndDeleted(String code, int deleted);
    //huydq - SSV - 05/05 - fix bug pentest - end


    List<DisposalWhDisposalUsageDetails> findByCodeAndDeleted(String code, int notDelete);

    @Query(value = """
        select
            d.CommodityCodeL1,
            d. CommodityNameL1,
            d.CommodityCodeL2,
            d.CommodityNameL2,
            d.code,
            FORMAT(o.UpdatedDTG, 'dd/MM/yyyy') UpdatedDTG,
            wctc.unit,
            d.unitPrice,
            d.TotalUsedQuantity total,
            d.totalAmount
          from
            wh_DisposalUsageDetails d,
            wh_CommodityTypeCategory wctc,
            wh_DisposalUsageOrders o
          where d.code = o.code and d.CommodityTypeCategoryID = wctc.CommodityTypeCategoryID and d.deleted <> 1 and  o.createdDTG between :startTime and :endTime and o.Status = 12 and d.code in :listCode
    union 
        select
            '' CommodityCodeL1,
            '' CommodityNameL1,
            wpd.CommodityCodeL2,
            wpd.CommodityNameL2,
            wduo.code,
            FORMAT(wduo.UpdatedDTG, 'dd/MM/yyyy') UpdatedDTG,
            wctc.unit,
            i.unitPrice,
            wpd.totalPublications total,
            wpd.TotalAmount
        from
            wh_PublicationDetails wpd,
            wh_DisposalUsageOrders wduo,
            wh_Inventory i,
            wh_CommodityTypeCategory wctc
        where
            i.CommodityTypeCategoryID = wctc.CommodityTypeCategoryID
            and wpd.InventoryID = i.InventoryID
            and wpd.Code = wduo.Code
            and wduo.CreatedDTG between :startTime and :endTime
            and wduo.code in :listCode
            and wduo.Status = 12
            and wduo.Deleted  <> 1
        """,nativeQuery = true)
    List<IExportWarehouseDTO> findWarehouseExport(LocalDateTime startTime, LocalDateTime endTime, List<String> listCode);

    DisposalWhDisposalUsageDetails findAllByIdAndDeleted(Integer id, Integer deleted);

    List<DisposalWhDisposalUsageDetails> findAllByIdIn(List<Integer> id);

    List<DisposalWhDisposalUsageDetails> findAllByCodeAndDeleted(String code, int notDelete);

    List<DisposalWhDisposalUsageDetails> findAllByCodeAndDeletedAndInventoryId(String code, Integer deleted, Integer inventoryId);//HoanNNT - SSV - 12/05
}
