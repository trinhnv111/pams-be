package com.smart.manage_warehouse.repository;

import com.smart.common.enums.ApprovalStatus;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.manage_warehouse.entity.CatCommodityTypeCategory;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryDTO;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryListDTO;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;

import java.util.List;
import java.util.Optional;

public interface CatCommodityTypeCategoryRepository extends JpaRepository<CatCommodityTypeCategory, Integer> {

    // tìm kiếm và lấy danh sách
    @Query("SELECT new com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryListDTO(" +
            "c.commodityTypeCategoryId, " +
            "c.code, " +
            "c.name, " +
            "c.nameCardPortal, " +
            "CONCAT(p.name, ' - ', p.code), " +
            "g.name, " +
            "cg.commonName, " +
            "ci.commonName, " +
            "pl.commonName, " +
            "cr.commonName, " +
            "cl.commonName, " +
            "d.commonName, " +
            "l.commonName, " +
            "m.commonName, " +
            "c.status, " +
            "c.approvalStatus, " +
            "c.createdDTG, " +
            "c.createdBy," +
            "c.parentID) " +
            "FROM CatCommodityTypeCategory c " +
            "LEFT JOIN CatCommodityTypeCategory p ON c.parentID = p.commodityTypeCategoryId " +
            "LEFT JOIN CatCommodityTypeCategory g ON p.parentID = g.commodityTypeCategoryId " +
            "LEFT JOIN CatCommon cg ON c.cardGroup = cg.commonCode " +
            "LEFT JOIN CatCommon ci ON c.cardIssuer = ci.commonCode " +
            "LEFT JOIN CatCommon pl ON c.productLine = pl.commonCode " +
            "LEFT JOIN CatCommon cr ON c.cardRank = cr.commonCode " +
            "LEFT JOIN CatCommon cl ON c.cardLine = cl.commonCode " +
            "LEFT JOIN CatCommon d ON c.department = d.commonCode " +
            "LEFT JOIN CatCommon l ON c.personalizedPrintingLocation = l.commonCode " +
            "LEFT JOIN CatCommon m ON c.personalizedPrintingMethod = m.commonCode " +
            "WHERE c.level = 3 AND c.deleted = 0 " +
            "AND ((:#{#filter.text} = '' ) " +
            "   or (LOWER(c.name) LIKE CONCAT('%', TRIM(LOWER(:#{#filter.text})), '%')) " +
            "   or (LOWER(c.code) LIKE CONCAT('%', TRIM(LOWER(:#{#filter.text})), '%')) " +
            ") " +
            "AND (:#{#filter.code} IS NULL OR c.code LIKE CONCAT('%', :#{#filter.code}, '%')) " +
            "AND (:#{#filter.nameCardPortal} IS NULL OR LOWER(c.nameCardPortal) LIKE CONCAT('%', TRIM(LOWER(:#{#filter.nameCardPortal})), '%')) " +
            "AND (:#{#filter.nameLevel3} IS NULL OR c.name LIKE CONCAT('%', :#{#filter.nameLevel3}, '%')) " +
            "AND (:#{#filter.cardGroup} IS NULL OR cg.commonCode LIKE CONCAT('%', :#{#filter.cardGroup}, '%')) " +
            "AND (:#{#filter.cardIssuer} IS NULL OR ci.commonCode LIKE CONCAT('%', :#{#filter.cardIssuer}, '%')) " +
            "AND (:#{#filter.productLine} IS NULL OR pl.commonCode LIKE CONCAT('%', :#{#filter.productLine}, '%')) " +
            "AND (:#{#filter.cardRank} IS NULL OR cr.commonCode LIKE CONCAT('%', :#{#filter.cardRank}, '%')) " +
            "AND (:#{#filter.cardLine} IS NULL OR cl.commonCode LIKE CONCAT('%', :#{#filter.cardLine}, '%')) " +
            "AND (:#{#filter.department} IS NULL OR d.commonCode LIKE CONCAT('%', :#{#filter.department}, '%')) " +
            "AND (:#{#filter.personalizedPrintingLocation} IS NULL OR l.commonName LIKE CONCAT('%', :#{#filter.personalizedPrintingLocation}, '%')) " +
            "AND (:#{#filter.personalizedPrintingMethod} IS NULL OR m.commonName LIKE CONCAT('%', :#{#filter.personalizedPrintingMethod}, '%')) " +
            "AND (:#{#filter.status} IS NULL OR c.status = :#{#filter.status}) " +
            "AND (:#{#filter.approvalStatus} IS NULL OR c.approvalStatus = :#{#filter.approvalStatus}) " +
            "AND (:#{#filter.createdDTG} IS NULL OR CAST(c.createdDTG AS date) = CAST(:#{#filter.createdDTG} AS date)) " +
            "AND (:#{#filter.createdBy} IS NULL OR c.createdBy = :#{#filter.createdBy}) " +
            "ORDER BY c.createdDTG DESC")
    Page<CatCommodityTypeCategoryListDTO> findLevel3WithParentAndGrandparent(@Param("filter") CatCommodityTypeCategorySearchRequest filter, Pageable pageable);


    //chi tiết
    @Query("SELECT new com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryDTO(" +
            "c.commodityTypeCategoryId, " +
            "c.code, " +
            "c.name, " +
            "c.nameCardPortal, " +
            "c.parentID, " +
            "c.feeCode, " +
            "c.cardGroup, " +
            "c.cardIssuer, " +
            "c.productLine, " +
            "c.cardRank, " +
            "c.cardLine, " +
            "c.department, " +
            "c.personalizedPrintingLocation, " +
            "c.personalizedPrintingMethod, " +
            "c.productTypeTE66, " +
            "c.cardRankTE66, " +
            "c.cardBlankTE66, " +
            "c.blankTypeTE66, " +
            "c.status, " +
            "c.approvalStatus, " +
            "c.createdDTG, " +
            "c.createdBy, " +
            "c.shortCommodityName, " +
            "c.level2CardHintCode," +
            "c.keyRule) " +
            "FROM CatCommodityTypeCategory c " +
            "WHERE c.commodityTypeCategoryId = :id AND c.deleted = 0")
    Optional<CatCommodityTypeCategoryDTO> findDetailById(@Param("id") Integer id);

    List<CatCommodityTypeCategory> findByLevelAndDeleted(Integer level, Integer deleted);

    Optional<CatCommodityTypeCategory> findByCommodityTypeCategoryIdAndDeleted(Integer id, Integer deleted);

    @Query("SELECT c FROM CatCommodityTypeCategory c WHERE c.deleted = 0")
    List<CatCommodityTypeCategory> findAllActive();

    List<CatCommodityTypeCategory> findByCodeAndDeleted(String code, Integer deleted);
    List<CatCommodityTypeCategory> findByCodeAndApprovalStatusAndDeleted(@Size(max = 32) String code, ApprovalStatus approvalStatus, Integer deleted);


    Optional<CatCommodityTypeCategory> findByNameAndLevelAndDeleted(String name, Integer level, Integer deleted);
    Optional<CatCommodityTypeCategory> findByCodeAndLevelAndDeleted(String code, Integer level, Integer deleted);
    List<CatCommodityTypeCategory> findByLevel2CardHintCodeAndDeletedAndApprovalStatus(String level2CardHintCode, Integer deleted, ApprovalStatus approvalStatus);

    @Query("SELECT c.name FROM CatCommodityTypeCategory c WHERE c.level = :level AND c.deleted = 0")
    List<String> findNamesByLevel(@Param("level") Integer level);



    @Query("SELECT new com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryListDTO(" +
            "c.commodityTypeCategoryId, " +
            "c.code, " +
            "c.name, " +
            "c.nameCardPortal, " +
            "CONCAT(p.name, ' - ', p.code), " +
            "g.name, " +
            "cg.commonName, " +
            "ci.commonName, " +
            "pl.commonName, " +
            "cr.commonName, " +
            "cl.commonName, " +
            "d.commonName, " +
            "l.commonName, " +
            "m.commonName, " +
            "c.status, " +
            "c.approvalStatus, " +
            "c.createdDTG, " +
            "c.createdBy," +
            "c.parentID) " +
            "FROM CatCommodityTypeCategory c " +
            "LEFT JOIN CatCommodityTypeCategory p ON c.parentID = p.commodityTypeCategoryId " +
            "LEFT JOIN CatCommodityTypeCategory g ON p.parentID = g.commodityTypeCategoryId " +
            "LEFT JOIN CatCommon cg ON c.cardGroup = cg.commonCode " +
            "LEFT JOIN CatCommon ci ON c.cardIssuer = ci.commonCode " +
            "LEFT JOIN CatCommon pl ON c.productLine = pl.commonCode " +
            "LEFT JOIN CatCommon cr ON c.cardRank = cr.commonCode " +
            "LEFT JOIN CatCommon cl ON c.cardLine = cl.commonCode " +
            "LEFT JOIN CatCommon d ON c.department = d.commonCode " +
            "LEFT JOIN CatCommon l ON c.personalizedPrintingLocation = l.commonCode " +
            "LEFT JOIN CatCommon m ON c.personalizedPrintingMethod = m.commonCode " +
            "WHERE c.level = 3 AND c.deleted = 0 " +
            "AND ((:#{#filter.text} = '' ) " +
            "   or (LOWER(c.name) LIKE CONCAT('%', TRIM(LOWER(:#{#filter.text})), '%')) " +
            "   or (LOWER(c.code) LIKE CONCAT('%', TRIM(LOWER(:#{#filter.text})), '%')) " +
            ") " +
            "AND (:#{#listParentIds} is null or c.parentID in (:#{#listParentIds})) " +
            "AND (:#{#filter.code} IS NULL OR c.code LIKE CONCAT('%', :#{#filter.code}, '%')) " +
            "AND (:#{#filter.nameCardPortal} IS NULL OR LOWER(c.nameCardPortal) LIKE CONCAT('%', TRIM(LOWER(:#{#filter.nameCardPortal})), '%')) " +
            "AND (:#{#filter.nameLevel3} IS NULL OR c.name LIKE CONCAT('%', :#{#filter.nameLevel3}, '%')) " +
            "AND (:#{#filter.cardGroup} IS NULL OR cg.commonCode LIKE CONCAT('%', :#{#filter.cardGroup}, '%')) " +
            "AND (:#{#filter.cardIssuer} IS NULL OR ci.commonCode LIKE CONCAT('%', :#{#filter.cardIssuer}, '%')) " +
            "AND (:#{#filter.productLine} IS NULL OR pl.commonCode LIKE CONCAT('%', :#{#filter.productLine}, '%')) " +
            "AND (:#{#filter.cardRank} IS NULL OR cr.commonCode LIKE CONCAT('%', :#{#filter.cardRank}, '%')) " +
            "AND (:#{#filter.cardLine} IS NULL OR cl.commonCode LIKE CONCAT('%', :#{#filter.cardLine}, '%')) " +
            "AND (:#{#filter.department} IS NULL OR d.commonCode LIKE CONCAT('%', :#{#filter.department}, '%')) " +
            "AND (:#{#filter.personalizedPrintingLocation} IS NULL OR l.commonName LIKE CONCAT('%', :#{#filter.personalizedPrintingLocation}, '%')) " +
            "AND (:#{#filter.personalizedPrintingMethod} IS NULL OR m.commonName LIKE CONCAT('%', :#{#filter.personalizedPrintingMethod}, '%')) " +
            "AND (:#{#filter.status} IS NULL OR c.status = :#{#filter.status}) " +
            "AND (:#{#filter.approvalStatus} IS NULL OR c.approvalStatus = :#{#filter.approvalStatus}) " +
            "AND (:#{#filter.createdDTG} IS NULL OR CAST(c.createdDTG AS date) = CAST(:#{#filter.createdDTG} AS date)) " +
            "AND (:#{#filter.createdBy} IS NULL OR c.createdBy = :#{#filter.createdBy}) " +
            "ORDER BY c.createdDTG DESC")
    Page<CatCommodityTypeCategoryListDTO> findLevel3WithParentAndGrandparentV2(
            @Param("filter") CatCommodityTypeCategorySearchRequest filter,
            @Param("listParentIds") List<Integer> listParentIds,
            Pageable pageable);

}

