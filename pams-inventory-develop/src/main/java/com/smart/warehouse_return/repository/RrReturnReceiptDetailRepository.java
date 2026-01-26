package com.smart.warehouse_return.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.warehouse_return.entity.RrReturnReceiptDetail;
import com.smart.warehouse_return.model.dto.ReturnReceiptDetailsDTO;
import com.smart.warehouse_return.model.dto.ReturnReceiptReportDTO;
import com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO;

import java.math.BigDecimal;
import java.util.List;

//huydq - SSV - 05/05 - fix bug cr - begin

@Repository
public interface RrReturnReceiptDetailRepository extends JpaRepository<RrReturnReceiptDetail, Integer> {
    //huydq - SSV - 12/05 - begin
    @Query("SELECT new com.smart.warehouse_return.model.dto.ReturnReceiptDetailsDTO("
            + "rd.id, "
            + "rd.returnReceiptID, "
            + "rd.glCode, "
            + "rd.tagReturn, "
            + "ctc.nameCardPortal, "
            + "rd.commodityCode, "
            + "ctc.name, "
            + "rd.contractNo, "
            + "rd.quantity, "
            + "rd.quantityReturn, "
            + "rd.price, "
            + "rd.disposalUsageDetailsId, "
            + "rd.receivingGLCode, "
            + "rd.printLocation, "
            + "rd.unitPrice, "
            + "rd.unitPublication, "
            + "rd.personalizedPrice, "
            + "rd.reason, "
            + "CASE WHEN EXISTS ("
            + "    SELECT 1 FROM RrDisposalUsageDetail dud "
            + "    JOIN RrDisposalUsageOrder duo ON dud.code = duo.code "
            + "    WHERE dud.tag = rd.tagReturn AND duo.status = 12 AND duo.deleted = 0"
            + ") THEN true ELSE false END," +
            "  rd.wareHouseId"
            + ") "
            + "FROM RrReturnReceiptDetail rd "
            + "LEFT JOIN RrCommodityTypeCategory ctc ON rd.commodityTypeCategoryID = ctc.id "
            + "WHERE rd.returnReceiptID = :returnReceiptId AND rd.deleted = 0 AND "
            + " (:searchText IS NULL OR :searchText = '' "
            + "     OR LOWER(rd.glCode) LIKE LOWER(CONCAT('%', :searchText, '%')) "
            + "     OR LOWER(ctc.name) LIKE LOWER(CONCAT('%', :searchText, '%')) "
            + "     OR LOWER(ctc.nameCardPortal) LIKE LOWER(CONCAT('%', :searchText, '%')) "
            + "     OR LOWER(rd.commodityCode) LIKE LOWER(CONCAT('%', :searchText, '%')) "
            + "     OR LOWER(rd.tagReturn) LIKE LOWER(CONCAT('%', :searchText, '%')))")
    Page<ReturnReceiptDetailsDTO> findDetailsByReturnReceiptId(
            @Param("returnReceiptId") Integer returnReceiptId,
            @Param("searchText") String searchText,
            Pageable pageable);
    @Query("SELECT new com.smart.warehouse_return.model.dto.ReturnReceiptDetailsDTO("
            + "rd.id, "
            + "rd.returnReceiptID, "
            + "rd.glCode, "
            + "rd.tagReturn, "
            + "ctc.nameCardPortal, "
            + "rd.commodityCode, "
            + "ctc.name, "
            + "rd.contractNo, "
            + "rd.quantity, "
            + "rd.quantityReturn, "
            + "rd.price, "
            + "rd.disposalUsageDetailsId, "
            + "rd.receivingGLCode, "
            + "dc.commonName, "
            + "rd.unitPrice, "
            + "rd.unitPublication, "
            + "rd.personalizedPrice, "
            + "rd.reason, "
            + "CASE WHEN EXISTS ("
            + "    SELECT 1 FROM RrDisposalUsageDetail dud "
            + "    JOIN RrDisposalUsageOrder duo ON dud.code = duo.code "
            + "    WHERE dud.tag = rd.tagReturn AND duo.status = 12 AND duo.deleted = 0"
            + ") THEN true ELSE false END," +
            "  rd.wareHouseId"
            + ") "
            + "FROM RrReturnReceiptDetail rd "
            + "LEFT JOIN RrCommodityTypeCategory ctc ON rd.commodityTypeCategoryID = ctc.id "
            + "LEFT JOIN DisposalCommon dc ON upper(trim(dc.commonCode)) = upper(trim(rd.printLocation)) "
            + "WHERE rd.returnReceiptID = :returnReceiptId AND rd.deleted = 0")
    List<ReturnReceiptDetailsDTO> getDetailForExcel(
            @Param("returnReceiptId") Integer returnReceiptId);
//huydq - SSV - 12/05 - end

    List<RrReturnReceiptDetail> findByReturnReceiptIDAndDeleted(Integer returnReceiptID, Integer deleted);
    @Transactional
    @Modifying
    @Query("UPDATE RrReturnReceiptDetail r SET r.deleted = :deleted WHERE r.id = :detailId")
    int updateDetailDeleted(@Param("detailId") Integer detailId, @Param("deleted") Integer deleted);
    @Transactional
    @Modifying
    @Query("UPDATE RrReturnReceiptDetail r SET r.deleted = :deleted WHERE r.returnReceiptID = :returnReceiptId")
    int updateAllDetailsDeletedByReceiptId(@Param("returnReceiptId") Integer returnReceiptId, @Param("deleted") Integer deleted);

    List<RrReturnReceiptDetail> findByTagReturnAndReturnReceiptIDAndDeleted(String tagReturn, Integer returnReceiptId, Integer deleted);

    List<RrReturnReceiptDetail> findByTagReturnAndDeletedAndReturnReceiptIDNot(String tagReturn, Integer deleted, Integer returnReceiptId);

    List<RrReturnReceiptDetail> findByTagReturnAndReturnReceiptIDAndDeletedAndIdNot(
            String tagReturn, Integer returnReceiptId, Integer deleted, Integer id);

    @Query("SELECT SUM(rd.quantityReturn * rd.price) " +
            "FROM RrReturnReceiptDetail rd " +
            "WHERE rd.returnReceiptID = :returnReceiptId AND rd.deleted = 0")
    BigDecimal calculateTotalAmount(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT new com.smart.warehouse_return.model.dto.ReturnReceiptReportDTO(" +
            "c.nameCardPortal, " +
            "SUM(rd.quantityReturn)) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrCommodityTypeCategory c ON rd.commodityTypeCategoryID = c.id " +
            "WHERE rd.returnReceiptID = :returnReceiptId AND rd.deleted = 0 " +
            "GROUP BY c.nameCardPortal " +
            "ORDER BY c.nameCardPortal ASC")
    List<ReturnReceiptReportDTO> getReturnQuantitiesByNameCardPortal(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "rd.glCode, " +
            "rd.receivingGLCode, " +
            "w.name, " +
            "c.nameCardPortal, " +
            "SUM(rd.quantityReturn)) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrCommodityTypeCategory c ON rd.commodityTypeCategoryID = c.id " +
            "JOIN RrWarehouse w ON rd.receivingGLCode = w.gLCode " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0 " +
            "GROUP BY rd.glCode, rd.receivingGLCode, w.name, c.nameCardPortal " +
            "ORDER BY rd.receivingGLCode, c.nameCardPortal")
    List<WarehouseReturnReportDTO> getReturnQuantitiesByWarehouseAndProduct(@Param("returnReceiptId") Integer returnReceiptId);
    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "rd.glCode, " +
            "rd.receivingGLCode, " +
            "w.name, " +
            "c.nameCardPortal, " +
            "SUM(rd.quantityReturn)) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrCommodityTypeCategory c ON rd.commodityTypeCategoryID = c.id " +
            "JOIN RrWarehouse w ON rd.glCode = w.gLCode " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0 " +
            "GROUP BY rd.glCode, rd.receivingGLCode, w.name, c.nameCardPortal " +
            "ORDER BY rd.receivingGLCode, c.nameCardPortal")
    List<WarehouseReturnReportDTO> getReturnQuantitiesByWarehouseAndProduct1(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "rd.glCode, " +
            "rd.receivingGLCode, " +
            "w.name, " +
            "SUM(rd.quantityReturn)) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrWarehouse w ON rd.receivingGLCode = w.gLCode " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0 " +
            "GROUP BY rd.glCode, rd.receivingGLCode, w.name")
    List<WarehouseReturnReportDTO> getReturnQuantitiesByWarehouse(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "c.nameCardPortal, " +
            "SUM(rd.quantityReturn)) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrCommodityTypeCategory c ON rd.commodityTypeCategoryID = c.id " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0 " +
            "GROUP BY c.nameCardPortal")
    List<WarehouseReturnReportDTO> getReturnQuantitiesByProduct(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "SUM(rd.quantityReturn)) " +
            "FROM RrReturnReceiptDetail rd " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0")
    WarehouseReturnReportDTO getTotalReturnQuantity(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT r FROM RrReturnReceiptDetail r WHERE r.glCode = :glCode " +
            "AND r.commodityTypeCategoryID = :commodityTypeCategoryId " +
            "AND r.returnReceiptID = :returnReceiptId AND r.deleted = :deleted")
    List<RrReturnReceiptDetail> findByGlCodeAndCommodityTypeCategoryIDAndReturnReceiptIDAndDeleted(
            @Param("glCode") String glCode,
            @Param("commodityTypeCategoryId") Integer commodityTypeCategoryId,
            @Param("returnReceiptId") Integer returnReceiptId,
            @Param("deleted") Integer deleted);

    @Query("SELECT r FROM RrReturnReceiptDetail r WHERE r.glCode = :glCode " +
            "AND r.commodityTypeCategoryID = :commodityTypeCategoryId " +
            "AND r.returnReceiptID = :returnReceiptId AND r.deleted = :deleted " +
            "AND r.id != :id")
    List<RrReturnReceiptDetail> findByGlCodeAndCommodityTypeCategoryIDAndReturnReceiptIDAndDeletedAndIdNot(
            @Param("glCode") String glCode,
            @Param("commodityTypeCategoryId") Integer commodityTypeCategoryId,
            @Param("returnReceiptId") Integer returnReceiptId,
            @Param("deleted") Integer deleted,
            @Param("id") Integer id);

    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "rd.glCode, " +
            "rd.receivingGLCode, " +
            "w.name, " +
            "c.nameCardPortal, " +
            "SUM(rd.price * rd.quantityReturn ), " +
            "cm.commonName, " +
            "c.feeCode) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrCommodityTypeCategory c ON rd.commodityTypeCategoryID = c.id " +
            "JOIN RrWarehouse w ON rd.receivingGLCode = w.gLCode " +
            "JOIN RrCommon cm ON cm.commonCode = c.department WHERE " +
            " rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0 " +
            "GROUP BY rd.glCode, rd.receivingGLCode, w.name, c.nameCardPortal, cm.commonName, c.feeCode " +
            "ORDER BY rd.receivingGLCode, c.nameCardPortal")
    List<WarehouseReturnReportDTO> getReturnTotalAmountWithDepartmentAndFeeCode(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "rd.glCode, " +
            "rd.receivingGLCode, " +
            "w.name, " +
            "SUM(rd.price * rd.quantityReturn)) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrWarehouse w ON rd.receivingGLCode = w.gLCode " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0 " +
            "GROUP BY rd.glCode, rd.receivingGLCode, w.name")
    List<WarehouseReturnReportDTO> getReturnTotalAmountByWarehouse(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "c.nameCardPortal, " +
            "SUM(rd.price * rd.quantityReturn )) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrCommodityTypeCategory c ON rd.commodityTypeCategoryID = c.id " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0 " +
            "GROUP BY c.nameCardPortal")
    List<WarehouseReturnReportDTO> getReturnTotalAmountByProduct(@Param("returnReceiptId") Integer returnReceiptId);

    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "SUM(COALESCE(rd.price, 0) * COALESCE(rd.quantityReturn, 0))) " +
            "FROM RrReturnReceiptDetail rd " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0")
    WarehouseReturnReportDTO getReturnTotalAmount(@Param("returnReceiptId") Integer returnReceiptId);

    //huydq - SSV - 21/05 - begin
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Transactional
    @Query("SELECT r FROM RrReturnReceiptDetail r WHERE r.tagReturn = :tagReturn AND r.returnReceiptID = :returnReceiptId AND r.deleted = :deleted ")
    List<RrReturnReceiptDetail> findByTagReturnAndReturnReceiptIDAndDeletedWithLock(
            @Param("tagReturn") String tagReturn,
            @Param("returnReceiptId") Integer returnReceiptId,
            @Param("deleted") Integer deleted);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RrReturnReceiptDetail r WHERE r.tagReturn = :tagReturn AND r.deleted = :deleted AND r.returnReceiptID != :returnReceiptId ")
    List<RrReturnReceiptDetail> findByTagReturnAndDeletedAndReturnReceiptIDNotWithLock(
            @Param("tagReturn") String tagReturn,
            @Param("deleted") Integer deleted,
            @Param("returnReceiptId") Integer returnReceiptId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Transactional
    @Query("SELECT r FROM RrReturnReceiptDetail r WHERE r.tagReturn = :tagReturn AND r.returnReceiptID = :returnReceiptId AND r.deleted = :deleted AND r.id != :id ")
    List<RrReturnReceiptDetail> findByTagReturnAndReturnReceiptIDAndDeletedAndIdNotWithLock(
            @Param("tagReturn") String tagReturn,
            @Param("returnReceiptId") Integer returnReceiptId,
            @Param("deleted") Integer deleted,
            @Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Transactional
    @Query("SELECT r FROM RrReturnReceiptDetail r WHERE r.tagReturn = :tagReturn AND r.deleted = :deleted")
    List<RrReturnReceiptDetail> findByTagReturnAndDeletedWithLock(
            @Param("tagReturn") String tagReturn,
            @Param("deleted") Integer deleted);


    //huydq - SSV - 21/05 - end
    @Query("SELECT new com.smart.warehouse_return.model.dto.WarehouseReturnReportDTO(" +
            "c.nameCardPortal, " +
            "AVG(COALESCE(rd.price, 0))) " +
            "FROM RrReturnReceiptDetail rd " +
            "JOIN RrCommodityTypeCategory c ON rd.commodityTypeCategoryID = c.id " +
            "WHERE rd.returnReceiptID = :returnReceiptId " +
            "AND rd.deleted = 0 " +
            "GROUP BY c.nameCardPortal")
    List<WarehouseReturnReportDTO> getAverageUnitPriceByProduct(@Param("returnReceiptId") Integer returnReceiptId);
    @Query("SELECT d FROM RrReturnReceiptDetail d WHERE d.tagReturn IN :tagReturns AND d.deleted = :deleted")
    List<RrReturnReceiptDetail> findByTagReturnInAndDeletedWithLock(
            @Param("tagReturns") List<String> tagReturns,
            @Param("deleted") int deleted);



}
//huydq - SSV - 05/05 - fix bug cr - end


