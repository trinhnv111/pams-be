package com.smart.transfer.repository.request;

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
import com.smart.transfer.entity.TransferTransferDetail;
import com.smart.transfer.model.dto.SmbCardExportDTO;
import com.smart.transfer.model.dto.SmbCardImportDTO;
import com.smart.transfer.model.response.WhCommodityTypeCategoryProjection;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface TransferDetailRepository extends JpaRepository<TransferTransferDetail, Integer> {
    @Query(value = "SELECT td.CommodityTypeCategoryID as commodityTypeCategoryID,\n" +
            "             td.NameCardPortal as nameCardPortal, td.Code as code, td.Name as name \n" +
            "            FROM card.wh_CommodityTypeCategory td \n" +
            "            WHERE td.Deleted = 0 \n" +
            "            AND td.ProductTypeTE66 = :productTypeTE66 \n" +
            "            AND td.CardRankTE66 = :cardRankTE66 \n" +
            "            AND td.CardBlankTE66 = :cardBlankTE66 \n" +
            "            AND ISNULL(td.BlankTypeTE66, '') = ISNULL(:blankTypeTE66, '') AND td.Status = 21 AND td.Approval_status = 1",
            nativeQuery = true)
    WhCommodityTypeCategoryProjection findByTE66(@Param("productTypeTE66") String productTypeTE66,
                                                 @Param("cardRankTE66") String cardRankTE66,
                                                 @Param("cardBlankTE66") String cardBlankTE66,
                                                 @Param("blankTypeTE66") String blankTypeTE66
    );
    @Query(value = """
    SELECT 
        td.CommodityTypeCategoryID AS commodityTypeCategoryID,
        td.NameCardPortal AS nameCardPortal,
        td.Code AS code,
        td.Name AS name,
        td.ProductTypeTE66 AS productTypeTE66,
        td.CardRankTE66 AS cardRankTE66,
        td.CardBlankTE66 AS cardBlankTE66,
        ISNULL(td.BlankTypeTE66,'') AS blankTypeTE66
    FROM card.wh_CommodityTypeCategory td
    WHERE td.Deleted = 0
      AND td.Status = 21
      AND td.Approval_status = 1
      AND (td.ProductTypeTE66, td.CardRankTE66, td.CardBlankTE66, ISNULL(td.BlankTypeTE66,''))
          IN (:conditions)
""", nativeQuery = true)
    List<WhCommodityTypeCategoryProjection> findByTE66Batch(
            @Param("conditions") List<Object[]> conditions
    );


    Optional<TransferTransferDetail> findByTransferDetailsId(Integer transferDetailsId);
    List<TransferTransferDetail> findByTransferOrderIdAndDeleted(Integer transferOrderId,int deleted);

    @Transactional
    @Query("DELETE FROM TransferTransferDetail d WHERE d.transferOrderId = :transferOrderId")
    @Modifying(clearAutomatically = true)
    void deleteByTransferOrderId(@Param("transferOrderId") Integer transferOrderId);

    @Transactional
    @Modifying
    @Query("UPDATE TransferTransferDetail t SET t.deleted = :deleted " +
            "WHERE t.transferDetailsId = :id")
    void updateDetailDeleted(@Param("id") Integer id, @Param("deleted") Integer deleted);

    @Transactional
    @Modifying
    @Query("UPDATE TransferTransferDetail d SET d.deleted = :deleted WHERE d.transferDetailsId IN :ids")
    void updateAllDetailDeleted(@Param("ids") List<Integer> ids, @Param("deleted") int deleted);

    @Query("SELECT new com.smart.transfer.model.dto.SmbCardImportDTO("
            + "td.transferDetailsId, "
            + "td.code, "
            + "td.name, "
            + "td.quantityOrder, "
            + "td.quantityTransfer, "
            + "(td.quantityOrder - COALESCE(td.quantityTransfer, 0)),"
            + " 0 , td.transfer, wtc.nameCardPortal )"
            + "FROM TransferTransferDetail td "
            + "LEFT JOIN TransferCommodityTypeCategory wtc ON wtc.commodityTypeCategoryId = td.commodityTypeCategoryId "
            + "WHERE td.transferOrderId = :transferOrderId "
            + "AND td.deleted = 0 "
            + "AND (:searchText IS NULL OR :searchText = '' "
            + "     OR LOWER(td.name) LIKE LOWER(CONCAT('%', :searchText, '%')) "
            + "     OR LOWER(td.code) LIKE LOWER(CONCAT('%', :searchText, '%')))")
    Page<SmbCardImportDTO> findSmbDetailsByTransferOrderId(
            @Param("transferOrderId") Integer transferOrderId,
            @Param("searchText") String searchText,
            Pageable pageable);
    List<TransferTransferDetail> findByTransferOrderIdAndCommodityTypeCategoryIdAndDeleted(
            Integer transferOrderId, Integer commodityTypeCategoryId, Integer deleted);
    List<TransferTransferDetail> findByTransferOrderIdAndCommodityTypeCategoryIdAndDeletedAndTransferDetailsIdNot(
            Integer transferOrderId, Integer commodityTypeCategoryId, Integer deleted, Integer transferDetailsId);

    @Query("SELECT new com.smart.transfer.model.dto.SmbCardExportDTO("
            + "c.name, " // materialType: name của level 2
            + "td.code, " // productCode
            + "td.name, " // productName
            + " 'Chiếc', " // unit
            + "td.quantityOrder) " // quantity
            + "FROM TransferTransferDetail td "
            + "LEFT JOIN TransferCommodityTypeCategory c ON td.commodityTypeCategoryId = c.commodityTypeCategoryId "
            + "WHERE td.transferOrderId = :transferOrderId "
            + "AND td.deleted = 0")
    List<SmbCardExportDTO> findExportDataByTransferOrderId(@Param("transferOrderId") Integer transferOrderId);
    List<TransferTransferDetail> findByTempTagAndTransferOrderIdAndDeleted(String tempTag, Integer transferOrderId, Integer deleted);
    List<TransferTransferDetail> findByTransferOrderIdAndTempTagAndDeletedAndTransferDetailsIdNot(
            Integer transferOrderId, String tempTag, Integer deleted, Integer transferDetailsId);
    List<TransferTransferDetail> findByTransferOrderIdIn(List<Integer> transferOrderIds);
    //huydq - SSV - 12/05 - bug mantis 0004371 - begin
    @Query("SELECT d FROM TransferTransferDetail d JOIN TransferTransferOrder t on t.transferOrderId = d.transferOrderId " +
            "WHERE t.saveDraft = 0 and t.deleted = 0 and d.deleted = :deleted and d.tempTag = :tempTag")
    List<TransferTransferDetail> findByTempTagAndDeleted(@Param("tempTag") String tempTag, @Param("deleted") Integer deleted);
    //huydq - SSV - 12/05 - bug mantis 0004371 - end
    //huydq - SSV - 12/05 - bug mantis 0004409 - begin
    @Query("SELECT t FROM TransferTransferDetail t WHERE t.transferDetailsId IN :transferDetailsIds")
    List<TransferTransferDetail> findByTransferDetailsIdIn(@Param("transferDetailsIds") List<Integer> transferDetailsIds);
    //huydq - SSV - 12/05 - bug mantis 0004409 - end
    @Transactional
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d FROM TransferTransferDetail d
    WHERE d.transferOrderId = :transferOrderId
      AND d.code = :code
      AND d.deleted = 0
      AND EXISTS (
          SELECT 1 FROM TransferTransferOrder t
          WHERE t.transferOrderId = d.transferOrderId
            AND t.deleted = 0
            AND t.transferCardType = 'CM008.004'
      )
    """)
    Optional<TransferTransferDetail> findByTransferOrderIdAndCodeWithLock(
            @Param("transferOrderId") Long transferOrderId,
            @Param("code") String code
    );



    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Transactional
//    @Query("SELECT d FROM TransferTransferDetail d " +
//            "LEFT JOIN TransferTransferOrder t on t.transferOrderId = d.transferOrderId " +
//            "WHERE d.transferOrderId = :transferOrderId " +
//            "AND d.tempTag = :tempTag " +
//            "AND t.transferCardType = 'CM008.001' and t.deleted = 0 and d.deleted = 0")
//    @Query("SELECT d FROM TransferTransferDetail d " +
//            "LEFT JOIN TransferTransferOrder t on t.transferOrderId = d.transferOrderId " +
//            "WHERE d.transferOrderId = :transferOrderId " +
//            "AND d.tempTag = :tempTag " +
//            " and t.transferCardType in ('CM008.001', 'CM008.002') and d.deleted = 0")
    @Query("SELECT d FROM TransferTransferDetail d " +
            "WHERE d.transferOrderId = :transferOrderId " +
            "AND d.tempTag = :tempTag " +
            "AND d.deleted = 0 " +
            "AND d.transferOrderId IN (" +
            "   SELECT t.transferOrderId FROM TransferTransferOrder t " +
            "   WHERE t.transferCardType IN ('CM008.001', 'CM008.002') AND t.deleted = 0" +
            ")")
    Optional<TransferTransferDetail> findByTransferOrderNormalIdAndTempTagWithLock(
            Long transferOrderId,
            String tempTag
    );
    //huydq - SSV - 04/06 - begin

    @Query("SELECT COALESCE(SUM(t.quantityOrder), 0) FROM TransferTransferDetail t WHERE t.deleted = 0 " +
            "AND t.transferOrderId = :transferOrderId AND t.code = :code")
    Long calcQuantityByTransfer(Long transferOrderId, String code);
    //huydq - SSV - 04/06 - end

    //CR_044 bg
    @Query("SELECT new com.smart.transfer.model.dto.SmbCardImportDTO("
            + "td.transferDetailsId, "
            + "td.code, "
            + "td.name, "
            + "td.quantityOrder, "
            + "td.quantityTransfer, "
            + "(td.quantityOrder - COALESCE(td.quantityTransfer, 0)),"
            + " 0 , td.transfer, wtc.nameCardPortal )"
            + "FROM TransferTransferDetail td "
            + "LEFT JOIN TransferCommodityTypeCategory wtc ON wtc.commodityTypeCategoryId = td.commodityTypeCategoryId "
            + "WHERE td.transferOrderId = :transferOrderId "
            + "AND td.deleted = 0 ")
    List<SmbCardImportDTO> findSmbDetailsByTransferOrderIdForExcel(
            @Param("transferOrderId") Integer transferOrderId);
    //CR_044 end
    @Query("SELECT COALESCE(SUM(t.quantityOrder), 0) FROM TransferTransferDetail t WHERE t.deleted = 0 " +
            "AND t.transferOrderId = :transferOrderId AND t.code = :code AND t.location= :location")
    Long calcQuantityByTransferAndCategoryAndPrintLocation(Long transferOrderId, String code, String location);
    List<TransferTransferDetail> findByTempTagInAndDeleted(List<String> tempTags, Integer deleted);

}

