package com.smart.transfer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.model.response.ITransferReportResponse;

import java.util.List;

@Repository
public interface TransferTransferOrderRepository extends JpaRepository<TransferTransferOrder, Integer> {

    @Query("SELECT new com.smart.transfer.model.dto.InvTransferOrderDTO(" +
            "    ord.transferOrderId, " +
            "    ord.code, " +
            "    ord.createdFullName," +
            "    ord.organizationName, " +
            "    ord.createdDTG, " +
            "    cm.commonName, " +  // Giữ join cho transferType nếu cần
            "    ord.status, " +
            "    ord.transferCardType, " +  // Trả về transferCardType (commonCode)
            "    ord.transferBase) " +  // Thêm transferBase (commonCode)
            "from TransferTransferOrder ord " +
            "left join TransferTransferDetail details on ord.transferOrderId = details.transferOrderId and details.deleted = 0 " +
            "left join TransferCommon cm on ord.transferType = cm.commonCode " +  // Giữ join cho transferType nếu cần
            "left join TransferCommodityTypeCategory ctc on ctc.commodityTypeCategoryId = details.commodityTypeCategoryId and ctc.deleted = 0 " +
            "where ord.deleted = 0 " +
            "and ((:#{#filter.textSearch} is null or ord.code LIKE %:#{#filter.textSearch}%) " +
            "    or (:#{#filter.textSearch} is null or ctc.name LIKE %:#{#filter.textSearch}%) " +
            "    or (:#{#filter.textSearch} is null or ctc.code LIKE %:#{#filter.textSearch}%)) " +
            "and ((:#{#filter.fromDate} is null and :#{#filter.toDate} is null) or cast(ord.createdDTG as date) between cast(:#{#filter.fromDate} as date) and cast(:#{#filter.toDate} as date)) " +
            "and (:#{#filter.transferType} is null or ord.transferType = :#{#filter.transferType}) " +
            "and (:#{#filter.createdFullName} is null or ord.createdFullName LIKE %:#{#filter.createdFullName}%) " +
            "and (:#{#filter.status} is null or ord.status = :#{#filter.status}) " +
            "and (:#{#filter.organizationName} is null or ord.organizationName = :#{#filter.organizationName}) " +
            "group by ord.transferOrderId, ord.code, ord.createdFullName, ord.organizationName, ord.createdDTG, cm.commonName, ord.status, ord.transferCardType, ord.transferBase " +
            "order by ord.createdDTG desc")
    Page<InvTransferOrderDTO> search(@Param("filter") InvTransferOrderDTO.Request filter, Pageable pageable);



    @Query("SELECT new com.smart.transfer.model.dto.InvTransferOrderDTO(" +
            "    ord.transferOrderId, " +
            "    ord.code, " +
            "    ord.createdFullName," +
            "    ord.organizationName, " +
            "    ord.createdDTG, " +
            "    cm.commonName, " +
            "    ord.status, " +
            "    ord.transferCardType, " +  // Trả về transferCardType (commonCode)
            "    ord.transferBase) " +
            "from TransferTransferOrder ord " +
            "left join TransferTransferDetail details on ord.transferOrderId = details.transferOrderId and details.deleted = 0 " +
            "left join TransferCommon cm on ord.transferType = cm.commonCode " +
            "left join TransferCommon tc on ord.transferCardType = tc.commonCode " +  // Join với TransferCommon cho transferCardType
            "left join TransferCommodityTypeCategory ctc on ctc.commodityTypeCategoryId = details.commodityTypeCategoryId and ctc.deleted = 0 " +
            "where ord.deleted = 0 and ord.status not in (1,2,3) " +
            "and ((:#{#filter.textSearch} is null or ord.code LIKE %:#{#filter.textSearch}%) " +
            "    or (:#{#filter.textSearch} is null or ctc.name LIKE %:#{#filter.textSearch}%) " +
            "    or (:#{#filter.textSearch} is null or ctc.code LIKE %:#{#filter.textSearch}%)) " +
            "and ((:#{#filter.fromDate} is null and :#{#filter.toDate} is null) or cast(ord.createdDTG as date) between cast(:#{#filter.fromDate} as date) and cast(:#{#filter.toDate} as date)) " +
            "and (:#{#filter.transferType} is null or ord.transferType = :#{#filter.transferType}) " +
            "and (:#{#filter.createdFullName} is null or ord.createdFullName LIKE %:#{#filter.createdFullName}%) " +
            "and (:#{#filter.status} is null or ord.status = :#{#filter.status}) " +
            "and (:#{#filter.organizationName} is null or ord.organizationName = :#{#filter.organizationName}) " +
            "group by ord.transferOrderId, ord.code, ord.createdFullName, ord.organizationName, ord.createdDTG, cm.commonName, ord.status, tc.commonName " +
            "order by ord.createdDTG desc")
    Page<InvTransferOrderDTO> searchReceive(@Param("filter") InvTransferOrderDTO.Request filter, Pageable pageable);

    @Query("select ord " +
            "from TransferTransferOrder ord " +
            "where ord.deleted = 0 and 1=1 " +
            "and (:id is null or ord.transferOrderId = :id) ")
    TransferTransferOrder findByOrderId(Integer id);

    @Query("select distinct new com.smart.transfer.model.dto.InvTransferOrderDTO(ord.createdFullName) from TransferTransferOrder ord where ord.deleted = 0 and ord.createdFullName IS NOT NULL")
    List<InvTransferOrderDTO> findCreatedFullName();

    @Query("select distinct new com.smart.transfer.model.dto.InvTransferOrderDTO(wh.name) from TransferTransferOrder ord " +
            "join TransferWarehouse wh on ord.fromWarehouseId = wh.warehouseId  where ord.deleted = 0 and wh.deleted = 0")
    List<InvTransferOrderDTO> findFromWarehouseName();

    @Query(value = "SELECT ord.Code AS orderCode,\n" +
            "       cm.CommonName AS transferTypeName,\n" +
            "       wh.GLCode AS glCode,\n" +
            "       wh.WarehouseID AS warehouseId,\n" +
            "       wh.Name AS warehouseName,\n" +
//            "       SUM(CASE WHEN ab.code = '511003100' THEN tic.TransferQuantity ELSE 0 END) AS quantityJcb,\n" +
//            "       SUM(CASE WHEN ab.code = '511004105' THEN tic.TransferQuantity ELSE 0 END) AS quantityVisa,\n" +
//            "       SUM(CASE WHEN ab.code = '511009010' THEN tic.TransferQuantity ELSE 0 END) AS quantityActive,\n" +
//            "       SUM(CASE WHEN ab.code = '511004200' THEN tic.TransferQuantity ELSE 0 END) AS quantityVisaHi,\n" +
//            "       SUM(CASE WHEN ab.code = '523009006' THEN tic.TransferQuantity ELSE 0 END) AS quantityCleaningAlcohol,\n" +
//            "       SUM(CASE WHEN ab.code = '523009004' THEN tic.TransferQuantity ELSE 0 END) AS quantityMerchandise,\n" +
            "       SUM(CASE WHEN ab.code IN (:codeQuantityJcb) THEN tic.TransferQuantity ELSE 0 END) AS quantityJcb,\n" +
            "       SUM(CASE WHEN ab.code IN (:codeQuantityVisa) THEN tic.TransferQuantity ELSE 0 END) AS quantityVisa,\n" +
            "       SUM(CASE WHEN ab.code IN (:codeQuantityActive) THEN tic.TransferQuantity ELSE 0 END) AS quantityActive,\n" +
            "       SUM(CASE WHEN ab.code IN (:codeQuantityVisaHi) THEN tic.TransferQuantity ELSE 0 END) AS quantityVisaHi,\n" +
            "       SUM(CASE WHEN ab.code IN (:codeQuantityCleaningAlcohol) THEN tic.TransferQuantity ELSE 0 END) AS quantityCleaningAlcohol,\n" +
            "       SUM(CASE WHEN ab.code IN (:codeQuantityMerchandise) THEN tic.TransferQuantity ELSE 0 END) AS quantityMerchandise,\n" +
            "       CAST(:fromDate AS VARCHAR) AS fromDate,\n" +
            "       CAST(:toDate AS VARCHAR) AS toDate,\n" +
            "       tc.CommonName AS transferCardTypeName " +  // Thêm transferCardType dưới dạng commonName từ TransferCommon
            "from card.wh_TransferInventoryContract tic\n" +
            "         LEFT join card.wh_TransferDetails td ON td.TransferDetailsID = tic.TransferDetailsID and td.Deleted = 0\n" +
            "         LEFT join card.wh_TransferOrders ord ON ord.TransferOrderID = td.TransferOrderID and tic.Deleted = 0\n" +
            "         LEFT join card.wh_Common_Card cm ON ord.TransferType = cm.CommonCode\n" +
            "         LEFT join card.wh_Common_Card tc ON ord.TransferCardType = tc.CommonCode " +  // Join với TransferCommon cho transferCardType
            "         LEFT join card.wh_Warehouse wh ON wh.WarehouseID = ord.ToWarehouseID AND wh.Deleted = 0\n" +
            "         left join card.wh_CommodityTypeCategory ab on ab.CommodityTypeCategoryID = td.CommodityTypeCategoryId\n" +
            "WHERE ord.Deleted = 0 AND ord.Status = 12 AND ord.CreatedDTG BETWEEN :fromDate AND DATEADD(SECOND, -1, DATEADD(DAY, 1, :toDate))\n" +
            "GROUP BY ord.Code, cm.CommonName, wh.GLCode, wh.WarehouseID, wh.Name, tc.CommonName",
            nativeQuery = true)
    List<ITransferReportResponse> findTransferReports(@Param("fromDate") String fromDate, @Param("toDate") String toDate,
                                                      @Param("codeQuantityJcb") List<String> codeQuantityJcb,
                                                      @Param("codeQuantityVisa") List<String> codeQuantityVisa,
                                                      @Param("codeQuantityActive") List<String> codeQuantityActive,
                                                      @Param("codeQuantityVisaHi") List<String> codeQuantityVisaHi,
                                                      @Param("codeQuantityCleaningAlcohol") List<String> codeQuantityCleaningAlcohol,
                                                      @Param("codeQuantityMerchandise") List<String> codeQuantityMerchandise);


    @Query("""
    SELECT new com.smart.transfer.model.dto.InvTransferOrderDTO(
        ord.transferOrderId,
        ord.code,
        ord.createdFullName,
        ord.toOrganization,
        cm.commonName,
        ord.createdDTG,
        ord.status,
        w.name,
        w2.name
    )
    from TransferTransferOrder ord
    left join TransferCommon cm on ord.transferBase = cm.commonCode
    left join TransferWarehouse w on w.warehouseId = ord.fromWarehouseId
    LEFT JOIN TransferWarehouse w2 ON w2.warehouseId = ord.toWarehouseId
    
    where ord.deleted = 0 and ord.saveDraft = 0
    and (
        (:#{#filter.textSearch} is null or ord.code LIKE %:#{#filter.textSearch}%)
        or (:#{#filter.textSearch} is null or cm.commonName LIKE %:#{#filter.textSearch}%)
        or (:#{#filter.textSearch} is null or w.name LIKE %:#{#filter.textSearch}%)
    )
    and (:#{#filter.transferCode} is null or ord.code LIKE %:#{#filter.transferCode}%)
    and (:#{#filter.fromWarehouseId} is  null or ord.fromWarehouseId = :#{#filter.fromWarehouseId})
    and (:#{#filter.fromWarehouse} is null or w.name LIKE %:#{#filter.fromWarehouse}%)
    and (:#{#filter.transferBase} is null or ord.transferBase LIKE %:#{#filter.transferBase}%)
    and (
        (:#{#filter.fromDate} is null or cast(ord.createdDTG as date) >= cast(:#{#filter.fromDate} as date))
        and (:#{#filter.toDate} is null or cast(ord.createdDTG as date) <= cast(:#{#filter.toDate} as date))
    )
    and (:#{#filter.createdFullName} is null or ord.createdFullName LIKE %:#{#filter.createdFullName}%)
    and (:#{#filter.status} is null or ord.status = :#{#filter.status})
        group by ord.transferOrderId, ord.code, ord.createdFullName, ord.organizationName, ord.createdDTG, cm.commonName,
         ord.status, ord.toOrganization, w.name, w2.name
    order by ord.transferOrderId desc
""")
    Page<InvTransferOrderDTO> searchForDcTransfer(@Param("filter") InvTransferOrderDTO.Request filter, Pageable pageable);




    @Query("""
    SELECT new com.smart.transfer.model.dto.InvTransferOrderDTO(
        ord.transferOrderId,
        ord.code,
        ord.createdFullName,    
        ord.toOrganization,
        cm.commonName,
        ord.createdDTG,
        ord.status,
        w.name,
        w2.name
    )
    from TransferTransferOrder ord
    left join TransferTransferDetail details on ord.transferOrderId = details.transferOrderId
    left join TransferCommon cm on ord.transferBase = cm.commonCode
    left join TransferCommodityTypeCategory ctc on ctc.commodityTypeCategoryId = details.commodityTypeCategoryId and ctc.deleted = 0
    left join TransferWarehouse w on w.warehouseId = ord.fromWarehouseId
    LEFT JOIN TransferWarehouse w2 ON w2.warehouseId = ord.toWarehouseId
    
    where ord.deleted = 0 and ord.saveDraft = 0 and 
    (
      :#{#filter.screen} = 2 or details.deleted = 0
    )
    and (
        (:#{#filter.textSearch} is null or ord.code LIKE %:#{#filter.textSearch}%)
        or (:#{#filter.textSearch} is null or cm.commonName LIKE %:#{#filter.textSearch}%)
        or (:#{#filter.textSearch} is null or w.name LIKE %:#{#filter.textSearch}%)
    )
    and (:#{#filter.transferCode} is null or ord.code LIKE %:#{#filter.transferCode}%)
    and (
        (:#{#filter.transferType} = 'CM001.001' and w2.glCode like %:#{#glCode}%)
        or (:#{#filter.transferType} <> 'CM001.001' and w2.glCode not like %:#{#glCode}%)
    )
    and (:#{#filter.fromWarehouseId} is  null or ord.fromWarehouseId = :#{#filter.fromWarehouseId})
    and (:#{#filter.fromWarehouse} is null or w.name LIKE %:#{#filter.fromWarehouse}%)
    and (:#{#filter.transferBase} is null or ord.transferBase LIKE %:#{#filter.transferBase}%)
    and (
        (:#{#filter.fromDate} is null or cast(ord.createdDTG as date) >= cast(:#{#filter.fromDate} as date))
        and (:#{#filter.toDate} is null or cast(ord.createdDTG as date) <= cast(:#{#filter.toDate} as date))
    )
    and (:#{#filter.createdFullName} is null or ord.createdFullName LIKE %:#{#filter.createdFullName}%)
    and ((:#{#filter.screen} = 2 and ord.status in (12, 14)) or (ord.status = :#{#filter.status}))
    and (:#{#filter.isTransfer} is null or details.transfer = :#{#filter.isTransfer})
    and ((:#{#filter.personalizedCard} is null) or (:#{#filter.personalizedCard} = 1L and details.tempTag is not null) or (:#{#filter.personalizedCard} = 0L and details.tempTag is null))
        group by ord.transferOrderId, ord.code, ord.createdFullName, ord.organizationName, ord.createdDTG, cm.commonName,
         ord.status, ord.toOrganization, w.name, w2.name
    order by ord.createdDTG desc
""")
//    and (:#{#filter.status} is null or ord.status = :#{#filter.status})
    Page<InvTransferOrderDTO> searchForDcTransferV2(@Param("filter") InvTransferOrderDTO.Request filter,String glCode, Pageable pageable);
    List<TransferTransferOrder> findByTransferOrderIdIn(List<Integer> transferOrderIds);

}



