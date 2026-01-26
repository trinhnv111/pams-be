package com.smart.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.transfer.entity.TransferCommodityTypeCategory;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TransferCommodityTypeCategoryRepository extends JpaRepository<TransferCommodityTypeCategory, Integer> {
    List<TransferCommodityTypeCategory> findByParentId(Long parentId);

    Optional<TransferCommodityTypeCategory> findByCodeAndDeleted(String code, Integer deleted);

    List<TransferCommodityTypeCategory> findAllByLevel(Integer level);

    @Query(value = "SELECT * from card.wh_CommodityTypeCategory " +
            "WHERE CAST(wh_CommodityTypeCategory.BreadCrumbCode AS VARCHAR) LIKE %:breadCrumbCode%",
            nativeQuery = true)
    List<TransferCommodityTypeCategory> findAllByBreadCrumbCodeContaining(String breadCrumbCode);

    TransferCommodityTypeCategory findByBreadCrumbCode(String breadCrumbCode);

    List<TransferCommodityTypeCategory> findAllByNameIn(List<String> names);
    @Query(value = "SELECT DISTINCT BlankTypeTE66 " +
            "from card.wh_CommodityTypeCategory " +
            "   WHERE BlankTypeTE66 IS NOT NULL", nativeQuery = true)
    List<String> findAllByDistinctBlankTypeTE66();
    @Query(value = "SELECT DISTINCT CardRankTE66 " +
            "from card.wh_CommodityTypeCategory " +
            "   WHERE CardRankTE66 IS NOT NULL", nativeQuery = true)
    List<String> findAllByDistinctCardRankTE66();
    @Query(value = "SELECT DISTINCT CardBlankTE66 " +
            "from card.wh_CommodityTypeCategory " +
            "   WHERE CardBlankTE66 IS NOT NULL", nativeQuery = true)
    List<String> findAllByDistinctCardBlankTE66();
    @Query(value = "SELECT DISTINCT ProductTypeTE66 " +
            "from card.wh_CommodityTypeCategory " +
            "   WHERE ProductTypeTE66 IS NOT NULL", nativeQuery = true)
    List<String> findAllByDistinctProductTypeTE66();
    @Query(value = "SELECT DISTINCT NameCardPortal " +
            "from card.wh_CommodityTypeCategory " +
            "   WHERE NameCardPortal IS NOT NULL", nativeQuery = true)
    List<String> findAllByDistinctNameCardPortal();
    TransferCommodityTypeCategory findByNameCardPortal(String nameCardPortal);

    @Query("SELECT c FROM TransferCommodityTypeCategory c WHERE LOWER(c.name) = LOWER(:name) AND c.deleted = 0")
    TransferCommodityTypeCategory findByName(@Param("name") String name);
    @Query(value = "SELECT DISTINCT c.*\n" +
            "            from card.wh_CommodityTypeCategory  c\n" +
            "            left join card.wh_CommodityConfigDetail cf on cf.CommodityCode = c.Code\n" +
            "            left join card.wh_Common_Card cm on cm.CommonCode = cf.PrintLocation\n" +
            "            WHERE c.Name = :name and c.Status = 21 and c.Approval_status = 1 and c.Deleted = 0" +
            " and (cm.CommonGroup = 2 or (c.Code like '52%' and c.Level =3))", nativeQuery = true)
    TransferCommodityTypeCategory findByNameSMB(@Param("name") String name);
    @Query(value = "SELECT DISTINCT c.Name\n" +
            "            from card.wh_CommodityTypeCategory  c\n" +
            "            left join card.wh_CommodityConfigDetail cf on cf.CommodityCode = c.Code\n" +
            "            left join card.wh_Common_Card cm on cm.CommonCode = cf.PrintLocation\n" +
            "            WHERE c.Name IS NOT NULL and c.Status = 21 and c.Approval_status = 1 and c.Deleted = 0" +
            " and (cm.CommonGroup = 2 or (c.Code like '52%' and c.Level =3))", nativeQuery = true)
    List<String> findAllByDistinctName();
    @Query("SELECT c.code FROM TransferCommodityTypeCategory c WHERE LOWER(c.nameCardPortal) = LOWER(:nameCardPortal) AND c.deleted = 0")
    String findCommodityCodeByNameCardPortal(@Param("nameCardPortal") String nameCardPortal);
    List<TransferCommodityTypeCategory> findByCodeInAndDeleted(List<String> codes, Integer deleted);
    List<TransferCommodityTypeCategory> findAllByLevelAndDeletedOrderByCode(Integer level, Integer deleted);
    @Query(value = """
    SELECT * FROM card.wh_CommodityTypeCategory
    WHERE Deleted = 0
      AND Status = 21
      AND Approval_status = 1
    """, nativeQuery = true)
    List<TransferCommodityTypeCategory> findAllCategoryActive();
    @Query(value = """
    SELECT DISTINCT c.*
    FROM card.wh_CommodityTypeCategory c
    LEFT JOIN card.wh_CommodityConfigDetail cf ON cf.CommodityCode = c.Code
    LEFT JOIN card.wh_Common cm ON cm.CommonCode = cf.PrintLocation
    WHERE c.Status = 21 
      AND c.Approval_status = 1 
      AND c.Deleted = 0
      AND (cm.CommonGroup = 2 OR (c.Code LIKE '52%' AND c.Level = 3))
    """, nativeQuery = true)
    List<TransferCommodityTypeCategory> findAllSmbCategories();
}


