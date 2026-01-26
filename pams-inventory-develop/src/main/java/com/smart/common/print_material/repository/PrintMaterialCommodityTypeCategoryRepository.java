package com.smart.common.print_material.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.common.print_material.entity.PrintMaterialCommodityTypeCategory;
import com.smart.common.print_material.model.dto.PMCommodityTypeCategoryDto;

import java.util.List;


@Repository
public interface PrintMaterialCommodityTypeCategoryRepository extends JpaRepository<PrintMaterialCommodityTypeCategory, Long> {
    @Query(
            "SELECT new com.smart.common.print_material.model.dto.PMCommodityTypeCategoryDto("
                    +"ct.name,"
                    +"ct.code)"
                    +"from PrintMaterialCommodityTypeCategory ct "
                    +"where ct.level = 3 and ct.deleted = 0 and ct.code like '51%' and"
                    + " (:searchText IS NULL OR :searchText = '' "
                    + "     OR LOWER(ct.name) LIKE LOWER(CONCAT('%', :searchText, '%')) "
                    + "     OR LOWER(ct.code) LIKE LOWER(CONCAT('%', :searchText, '%')))"
    )
    List<PMCommodityTypeCategoryDto> findCommodityTypeCategoryWithLevel3(@Param("searchText") String searchText);
    @Query(
            "SELECT new com.smart.common.print_material.model.dto.PMCommodityTypeCategoryDto("
                    +"ct.name,"
                    +"ct.code)"
                    +"from PrintMaterialCommodityTypeCategory ct "
                    +"where ct.level = 3 and ct.deleted = 0 and ct.code like '52%' and"
                    + " (:searchText IS NULL OR :searchText = '' "
                    + "     OR LOWER(ct.name) LIKE LOWER(CONCAT('%', :searchText, '%')) "
                    + "     OR LOWER(ct.code) LIKE LOWER(CONCAT('%', :searchText, '%')))"
    )
    List<PMCommodityTypeCategoryDto> findPrintMaterial(@Param("searchText") String searchText);
    @Query("SELECT ct.name FROM PrintMaterialCommodityTypeCategory ct JOIN PrintMaterialCommodityConfigDetail cf " +
            "ON cf.commodityCode = ct.code  WHERE cf.commodityCode = :commodityCode AND cf.printLocation = :printLocation" +
            " AND ct.deleted = 0")
    List<String> findNameByCode(@Param("commodityCode") String commodityCode, @Param("printLocation") String printLocation);


    @Query("Select ct.name FROM PrintMaterialCommodityTypeCategory ct where ct.code = :code AND ct.deleted = 0")
    String findNameByCode(@Param("code") String code);
    @Query("Select ct.code FROM PrintMaterialCommodityTypeCategory ct where ct.deleted = 0")
    List<String> findAllCodeCategory();
}

