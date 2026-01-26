package com.smart.transfer.repository.request;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.transfer.entity.TransferInfo;
import com.smart.transfer.model.dto.HiCardImportDTO;
import com.smart.transfer.model.dto.NormalCardImportDTO;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransferInfoRepository extends JpaRepository<TransferInfo, Integer> {
    Optional<TransferInfo> findByTransferDetailsID(Integer transferDetailsID);
    Optional<TransferInfo> findByTransferDetailsIDAndDeleted(Integer transferDetailsID, Integer deleted);

    @Query("SELECT new com.smart.transfer.model.dto.NormalCardImportDTO("
            + "td.transferDetailsId, ti.customerName, ti.levelPID, ti.customerCode, ti.embossedName, ti.cardNumber, "
            + "wtc.productTypeTE66, wtc.cardRankTE66, wtc.cardBlankTE66, wtc.blankTypeTE66, ti.limitAmount, "
            + "ti.issuanceMethod, ti.issuanceFee, ti.annualFee, td.issuingUnits, td.codeIssuingUnits, "
            + "td.receivingUnits, td.codeReceivingUnits, ti.issuanceDate, ti.encryptionDate, td.tempTag, "
            + "ti.cardDeliveryAddress, ti.status, ti.issuanceChannel, ti.businessProgram, ti.profileStatus, "
            + "ti.cardType, ti.linkedCardMHV, ti.linkedCardNHL, ti.caseID, ti.originalCardPrice, ti.newCardPrice, "
            + "ti.cardSerial, td.location, td.transfer, wtc.nameCardPortal) "
            + "FROM TransferTransferDetail td "
            + "LEFT JOIN TransferInfo ti ON ti.transferDetailsID = td.transferDetailsId "
            + "LEFT JOIN TransferCommodityTypeCategory wtc ON wtc.commodityTypeCategoryId = td.commodityTypeCategoryId "
            + "JOIN TransferTransferOrder tor ON td.transferOrderId = tor.transferOrderId "
            + "WHERE td.transferOrderId = :transferOrderId "
            + "AND td.deleted = 0 "
            + "AND (:searchText IS NULL OR :searchText = '' "
            + "     OR LOWER(td.tempTag) LIKE LOWER(CONCAT('%', :searchText, '%')) "
            + "     OR LOWER(wtc.productTypeTE66) LIKE LOWER(CONCAT('%', :searchText, '%')) "
            + "     OR LOWER(wtc.cardRankTE66) LIKE LOWER(CONCAT('%', :searchText, '%'))) ")
    Page<NormalCardImportDTO> findDetailsByTransferOrderId(
            @Param("transferOrderId") Integer transferOrderId,
            @Param("searchText") String searchText,
            Pageable pageable);
    @Query("SELECT new com.smart.transfer.model.dto.HiCardImportDTO("
            + "td.transferDetailsId, td.tempTag, ti.orderCode, ti.salesChannel, wtc.nameCardPortal, "
            + "tc.commonName, "  // Lấy commonName từ TransferCommon làm cardRank
            + "td.codeCurrentUnits, td.receivingUnits, td.codeReceivingUnits, ti.oldStatus, ti.newStatus, "
            + "ti.createdDate, ti.reason, ti.processingStatus, ti.description, ti.executor, td.location, "
            + "'', 0, td.transfer, wtc.nameCardPortal) "
            + "FROM TransferTransferDetail td "
            + "LEFT JOIN TransferInfo ti ON ti.transferDetailsID = td.transferDetailsId "
            + "LEFT JOIN TransferCommodityTypeCategory wtc ON wtc.commodityTypeCategoryId = td.commodityTypeCategoryId "
            + "LEFT JOIN TransferCommon tc ON tc.commonCode = wtc.cardRank "
            + "JOIN TransferTransferOrder tor ON td.transferOrderId = tor.transferOrderId "
            + "WHERE td.transferOrderId = :transferOrderId "
            + "AND td.deleted = 0 "
            + "AND (:searchText IS NULL OR :searchText = '' "
            + "     OR LOWER(td.tempTag) LIKE LOWER(CONCAT('%', :searchText, '%')) "
            + "     OR LOWER(wtc.nameCardPortal) LIKE LOWER(CONCAT('%', :searchText, '%'))) ")
    Page<HiCardImportDTO> findHiDetailsByTransferOrderId(
            @Param("transferOrderId") Integer transferOrderId,
            @Param("searchText") String searchText,
            Pageable pageable);

    @Transactional
    @Query("UPDATE TransferInfo i SET i.deleted = 1 WHERE i.transferDetailsID IN "
            + "(SELECT d.transferDetailsId FROM TransferTransferDetail d WHERE d.transferOrderId = :transferOrderId)")
    @Modifying
    void deleteByTransferOrderId(@Param("transferOrderId") Integer transferOrderId);

    @Transactional
    @Modifying
    @Query("UPDATE TransferInfo t SET t.deleted = :deleted "
            + "WHERE t.transferDetailsID = :detailId")
    void updateInfoDeleted(@Param("detailId") Integer detailId, @Param("deleted") Integer deleted);

    @Transactional
    @Modifying
    @Query("UPDATE TransferInfo i SET i.deleted = :deleted WHERE i.transferDetailsID IN :ids")
    void updateAllInfoDeleted(@Param("ids") List<Integer> ids, @Param("deleted") int deleted);

    @Transactional
    @Modifying
    @Query("DELETE FROM TransferInfo ti WHERE ti.transferDetailsID IN :ids")
    void deleteByTransferDetailsIds(@Param("ids") List<Integer> ids);

    @Transactional
    @Modifying
    @Query("UPDATE TransferInfo t SET t.deleted = :deleted WHERE t.transferDetailsID = :transferDetailsId")
    void deleteByTransferDetailsId(@Param("transferDetailsId") Integer transferDetailsId);

    List<TransferInfo> findAllByTransferDetailsIDInAndDeleted(List<Integer> transferInfoID, Integer deleted);

    //CR_044 bg
    @Query("SELECT new com.smart.transfer.model.dto.NormalCardImportDTO("
            + "td.transferDetailsId, ti.customerName, ti.levelPID, ti.customerCode, ti.embossedName, ti.cardNumber, "
            + "wtc.productTypeTE66, wtc.cardRankTE66, wtc.cardBlankTE66, wtc.blankTypeTE66, ti.limitAmount, "
            + "ti.issuanceMethod, ti.issuanceFee, ti.annualFee, td.issuingUnits, td.codeIssuingUnits, "
            + "td.receivingUnits, td.codeReceivingUnits, ti.issuanceDate, ti.encryptionDate, td.tempTag, "
            + "ti.cardDeliveryAddress, ti.status, ti.issuanceChannel, ti.businessProgram, ti.profileStatus, "
            + "ti.cardType, ti.linkedCardMHV, ti.linkedCardNHL, ti.caseID, ti.originalCardPrice, ti.newCardPrice, "
            + "ti.cardSerial, td.location, td.transfer, wtc.nameCardPortal) "
            + "FROM TransferTransferDetail td "
            + "LEFT JOIN TransferInfo ti ON ti.transferDetailsID = td.transferDetailsId "
            + "LEFT JOIN TransferCommodityTypeCategory wtc ON wtc.commodityTypeCategoryId = td.commodityTypeCategoryId "
            + "JOIN TransferTransferOrder tor ON td.transferOrderId = tor.transferOrderId "
            + "WHERE td.transferOrderId = :transferOrderId "
            + "AND td.deleted = 0")
    List<NormalCardImportDTO> findNormalDetailsByTransferOrderIdForExcel(
            @Param("transferOrderId") Integer transferOrderId);
    @Query("SELECT new com.smart.transfer.model.dto.HiCardImportDTO("
            + "td.transferDetailsId, td.tempTag, ti.orderCode, ti.salesChannel, wtc.nameCardPortal, "
            + "tc.commonName, "  // Lấy commonName từ TransferCommon làm cardRank
            + "td.codeCurrentUnits, td.receivingUnits, td.codeReceivingUnits, ti.oldStatus, ti.newStatus, "
            + "ti.createdDate, ti.reason, ti.processingStatus, ti.description, ti.executor, td.location, "
            + "'', 0, td.transfer, wtc.nameCardPortal) "
            + "FROM TransferTransferDetail td "
            + "LEFT JOIN TransferInfo ti ON ti.transferDetailsID = td.transferDetailsId "
            + "LEFT JOIN TransferCommodityTypeCategory wtc ON wtc.commodityTypeCategoryId = td.commodityTypeCategoryId "
            + "LEFT JOIN TransferCommon tc ON tc.commonCode = wtc.cardRank "
            + "JOIN TransferTransferOrder tor ON td.transferOrderId = tor.transferOrderId "
            + "WHERE td.transferOrderId = :transferOrderId "
            + "AND td.deleted = 0 ")
    List<HiCardImportDTO> findHiDetailsByTransferOrderIdForExcel(
            @Param("transferOrderId") Integer transferOrderId);
    //CR_044 end

    List<TransferInfo> findAllByTransferDetailsIDIn(List<Integer> transferDetailsID);

}
