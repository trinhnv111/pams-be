package com.smart.common.print_material.repository;

import com.smart.common.print_material.model.dto.PrintMaterialExcel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.common.print_material.entity.PrintMaterialCommodityConfigDetail;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.common.print_material.model.dto.PMCommodityTypeCategoryDto;

import java.util.List;
import java.util.Optional;


@Repository
public interface PrintMaterialCommodityConfigDetailRepository extends JpaRepository<PrintMaterialCommodityConfigDetail, Long> {
   @Query("select new com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto"
           + "(cc.id,"
           + "cc.commodityCode,"
           + "cc.commodityCode52,"
           + "cc.ratio,"
           + "cc.ratioNumerator,"
           + "cc.ratioDenominator,"
           + "cc.commonGroupCode,"
           + "cc.commondityConfigCode,"
           + "cc.printLocation,"
           + "cc.personalizedPrintingMethod,"
           + "'')"
           + " FROM PrintMaterialCommodityConfigDetail cc"
           + " WHERE cc.commodityCode = :commodityCode AND cc.printLocation = :printLocation "
           + " ORDER BY cc.commonGroupCode ASC")
   List<PMCommodityConfigDetailDto> findByCommodityCode(@Param("commodityCode") String commodityCode,
                                                        @Param("printLocation") String printLocation);
   @Query(
           "select new com.smart.common.print_material.model.dto.PMCommodityTypeCategoryDto(" +
                   "ct.name, " +
                   "ct.code," +
                   "cm.commonName," +
                   "cm2.commonName," +
                   "cm3.commonName," +
                   "ct.breadCrumbCode," +
                   "cm1.commonName) " +
                   "from PrintMaterialCommodityConfigDetail ccd " +
                   "join PrintMaterialCommodityTypeCategory ct on ct.code = ccd.commodityCode " +
                   "join PrintMaterialCommon cm on cm.commonCode = ccd.printLocation " +
                   "left join PrintMaterialCommon cm1 on cm1.commonCode = ccd.personalizedPrintingMethod " +
                   "left join PrintMaterialCommon cm2 on cm2.commonCode = ct.cardGroup " +
                   "left join PrintMaterialCommon cm3 on cm3.commonCode = ct.cardIssuer " +

                   "where (:searchText IS NULL OR :searchText = '' " +
                   "    OR LOWER(ct.name) LIKE LOWER(CONCAT('%', :searchText, '%')) " +
                   "    OR LOWER(ct.code) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
                   "group by ct.name, ct.code, cm.commonName, cm1.commonName, cm2.commonName, cm3.commonName, ct.breadCrumbCode " +
                   "order by MAX(ccd.updatedAt) desc"
   )
   Page<PMCommodityTypeCategoryDto> search(@Param("searchText") String searchText, Pageable pageable);
   List<PrintMaterialCommodityConfigDetail> findTopByCommondityConfigCodeStartingWithOrderByCommondityConfigCodeDesc(String prefix);
   Optional<PrintMaterialCommodityConfigDetail> findById(Integer id);
   @Query("SELECT cm.commonName FROM PrintMaterialCommodityConfigDetail cf" +
           " JOIN PrintMaterialCommon cm ON cf.printLocation = cm.commonCode" +
           " WHERE cf.commodityCode = :commodityCode GROUP BY cm.commonName")
   List<String> findAllPrintLocation(@Param("commodityCode") String commodityCode);



   @Query("select new com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto"
           + "(cc.id,"
           + "cc.commodityCode,"
           + "cc.commodityCode52,"
           + "cc.ratio,"
           + "cc.commonGroupCode,"
           + "cc.commondityConfigCode,"
           + "cc.printLocation,"
           + "cc.personalizedPrintingMethod)"
           + " FROM PrintMaterialCommodityConfigDetail cc"
           + " WHERE cc.commodityCode = :commodityCode "
           + " ORDER BY cc.commonGroupCode ASC")
   List<PMCommodityConfigDetailDto> findByCommodityCodeForDc(@Param("commodityCode") String commodityCode);


   @Query("select new com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto"
           + "(cc.id,"
           + "cc.commodityCode,"
           + "cc.commodityCode52,"
           + "cc.ratio,"
           + "cc.commonGroupCode,"
           + "cc.commondityConfigCode,"
           + "cc.printLocation,"
           + "cc.personalizedPrintingMethod)"
           + " FROM PrintMaterialCommodityConfigDetail cc"
           + " WHERE cc.commodityCode = :commodityCode AND cc.printLocation = :printLocation "
           + " ORDER BY cc.commonGroupCode ASC")
   List<PMCommodityConfigDetailDto> findByCommodityCodeForDcV2(@Param("commodityCode") String commodityCode, @Param("printLocation") String printLocation);


   @Query("select new com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto"
           + "(cc.id,"
           + "cc.commodityCode,"
           + "cc.commodityCode52,"
           + "cc.ratio,"
           + "cc.commonGroupCode,"
           + "cc.commondityConfigCode,"
           + "cc.printLocation,"
           + "cc.personalizedPrintingMethod)"
           + " FROM PrintMaterialCommodityConfigDetail cc"
           + " WHERE cc.commodityCode in (:commodityCode) AND cc.printLocation = :printLocation "
           + " ORDER BY cc.commonGroupCode ASC")
   List<PMCommodityConfigDetailDto> findByListCommodityCodeForDc(@Param("commodityCode") List<String> commodityCode, @Param("printLocation") String printLocation);
   @Query("""
    select new com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto(
        cc.id,
        cc.commodityCode,
        cc.commodityCode52,
        cc.ratio,
        cc.commonGroupCode,
        cc.commondityConfigCode,
        cc.printLocation,
        cc.personalizedPrintingMethod
    )
    FROM PrintMaterialCommodityConfigDetail cc
    WHERE cc.commodityCode IN :commodityCodes
      AND cc.printLocation = :printLocation
    ORDER BY cc.commonGroupCode ASC
    """)
   List<PMCommodityConfigDetailDto> findByCommodityCodesAndPrintLocation(@Param("commodityCodes") List<String> commodityCodes,
                                                                         @Param("printLocation") String printLocation);

   PrintMaterialCommodityConfigDetail findByCommodityCodeAndPrintLocationAndCommonGroupCode(String commodityCode, String printLocation, String commonGroupCode);
   List<PrintMaterialCommodityConfigDetail> findByCommodityCodeAndPrintLocation(String commodityCode, String printLocation);
   List<PrintMaterialCommodityConfigDetail> findAllByIdIn(List<Integer> ids);


//   @Query("select new com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto"
//           + "(cc.id,"
//           + "cc.commodityCode,"
//           + "cc.commodityCode52,"
//           + "cc.ratio,"
//           + "cc.commonGroupCode,"
//           + "cc.commondityConfigCode,"
//           + "cc.printLocation)"
//           + " FROM PrintMaterialCommodityConfigDetail cc" +
//           " join DcTransferDetailsPublicationEntity e on e.commondityCode52 = cc.commodityCode52"
//           + " WHERE cc.commodityCode = :commodityCode AND cc.printLocation = :printLocation " +
//           " and e.dcTransferDetailsId = :dcTransferDetailsId and e.deleted = 0"
//           + " ORDER BY cc.commonGroupCode ASC")
//   List<PMCommodityConfigDetailDto> findByListPublicForDc(
//           String commodityCode,
//           String printLocation,
//           Integer dcTransferDetailsId
//   );


   @Query(value = """
    SELECT 
        cc.ID,
        cc.CommodityCode,
        cc.CommodityCode52,
        cc.Ratio,
        cc.CommonGroupCode,
        cc.CommondityConfigCode,
        cc.PrintLocation,
        cc.personalizedPrintingMethod
    FROM card.wh_CommodityConfigDetail cc
    JOIN card.wh_DcTransferDetailsPublication e 
        ON e.CommondityCode52 = cc.CommodityCode52
    WHERE cc.CommodityCode = :commodityCode
      AND cc.PrintLocation = :printLocation
      AND e.DCTransferDetailsId = :dcTransferDetailsId
      AND e.Deleted = 0
    ORDER BY cc.CommonGroupCode ASC
    """, nativeQuery = true)
   List<Object[]> findByListPublicForDc(
           @Param("commodityCode") String commodityCode,
           @Param("printLocation") String printLocation,
           @Param("dcTransferDetailsId") Integer dcTransferDetailsId
   );

   //huydq_11_08_25_end
   @Query(value = """
           SELECT t.CommodityCode                                                              AS commodityCode,
       c.Name                                                                       AS name,
       cm.CommonName                                                                AS printLocation,
       cm2.CommonName                                                               AS cardGroup,
       cm3.CommonName                                                               AS cardIssuer,
       c.BreadCrumbName                                                             AS level2CardHintCode,
       cm1.CommonName                                                               AS personalizedPrintingMethod,
       MAX(CASE WHEN t1.CommonGroupCode = 'CM020.001' THEN t1.CommodityCode52 END)  AS HDSD_CommodityCode52,
       MAX(CASE WHEN t1.CommonGroupCode = 'CM020.001' THEN t1.RatioNumerator END)   AS HDSD_Ratio,
       MAX(CASE WHEN t1.CommonGroupCode = 'CM020.001' THEN t1.RatioDenominator END) AS HDSD_RatioDenominator,
       MAX(CASE WHEN t2.CommonGroupCode = 'CM020.002' THEN t2.CommodityCode52 END)  AS PhongBi_CommodityCode52,
       MAX(CASE WHEN t2.CommonGroupCode = 'CM020.002' THEN t2.RatioNumerator END)   AS PhongBi_Ratio,
       MAX(CASE WHEN t2.CommonGroupCode = 'CM020.002' THEN t2.RatioDenominator END) AS PhongBi_RatioDenominator,
       MAX(CASE WHEN t3.CommonGroupCode = 'CM020.003' THEN t3.CommodityCode52 END)  AS CuonMucInThe_CommodityCode52,
       MAX(CASE WHEN t3.CommonGroupCode = 'CM020.003' THEN t3.RatioNumerator END)   AS CuonMucInThe_Ratio,
       MAX(CASE WHEN t3.CommonGroupCode = 'CM020.003' THEN t3.RatioDenominator END) AS CuonMucInThe_RatioDenominator,
       MAX(CASE WHEN t4.CommonGroupCode = 'CM020.004' THEN t4.CommodityCode52 END)  AS RuyBangCVV_CommodityCode52,
       MAX(CASE WHEN t4.CommonGroupCode = 'CM020.004' THEN t4.RatioNumerator END)   AS RuyBangCVV_Ratio,
       MAX(CASE WHEN t4.CommonGroupCode = 'CM020.004' THEN t4.RatioDenominator END) AS RuyBangCVV_RatioDenominator,
       MAX(CASE WHEN t5.CommonGroupCode = 'CM020.005' THEN t5.CommodityCode52 END)  AS TemBaoMatSoCVV_CommodityCode52,
       MAX(CASE WHEN t5.CommonGroupCode = 'CM020.005' THEN t5.RatioNumerator END)   AS TemBaoMatSoCVV_Ratio,
       MAX(CASE WHEN t5.CommonGroupCode = 'CM020.005' THEN t5.RatioDenominator END) AS TemBaoMatSoCVV_RatioDenominator,
       MAX(CASE WHEN t6.CommonGroupCode = 'CM020.006' THEN t6.CommodityCode52 END)  AS TemNiemPhong_CommodityCode52,
       MAX(CASE WHEN t6.CommonGroupCode = 'CM020.006' THEN t6.RatioNumerator END)   AS TemNiemPhong_Ratio,
       MAX(CASE WHEN t6.CommonGroupCode = 'CM020.006' THEN t6.RatioDenominator END) AS TemNiemPhong_RatioDenominator,
       MAX(CASE WHEN t7.CommonGroupCode = 'CM020.007' THEN t7.CommodityCode52 END)  AS HopDongGoi_CommodityCode52,
       MAX(CASE WHEN t7.CommonGroupCode = 'CM020.007' THEN t7.RatioNumerator END)   AS HopDongGoi_Ratio,
       MAX(CASE WHEN t7.CommonGroupCode = 'CM020.007' THEN t7.RatioDenominator END) AS HopDongGoi_RatioDenominator
FROM card.wh_CommodityConfigDetail t
         JOIN card.wh_CommodityTypeCategory c on c.Code = t.CommodityCode
         JOIN card.wh_Common_Card cm ON cm.CommonCode = t.PrintLocation
         LEFT JOIN card.wh_Common_Card cm1 ON cm1.CommonCode = t.PersonalizedPrintingMethod
         LEFT JOIN card.wh_Common_Card cm2 ON cm2.CommonCode = c.CardGroup
         LEFT JOIN card.wh_Common_Card cm3 ON cm3.CommonCode = c.CardIssuer

         LEFT JOIN card.wh_CommodityConfigDetail t1
                   ON t1.CommodityCode = t.CommodityCode AND t1.PrintLocation = t.PrintLocation AND
                      t1.CommonGroupCode = 'CM020.001'
         LEFT JOIN card.wh_CommodityConfigDetail t2
                   ON t2.CommodityCode = t.CommodityCode AND t2.PrintLocation = t.PrintLocation AND
                      t2.CommonGroupCode = 'CM020.002'
         LEFT JOIN card.wh_CommodityConfigDetail t3
                   ON t3.CommodityCode = t.CommodityCode AND t3.PrintLocation = t.PrintLocation AND
                      t3.CommonGroupCode = 'CM020.003'
         LEFT JOIN card.wh_CommodityConfigDetail t4
                   ON t4.CommodityCode = t.CommodityCode AND t4.PrintLocation = t.PrintLocation AND
                      t4.CommonGroupCode = 'CM020.004'
         LEFT JOIN card.wh_CommodityConfigDetail t5
                   ON t5.CommodityCode = t.CommodityCode AND t5.PrintLocation = t.PrintLocation AND
                      t5.CommonGroupCode = 'CM020.005'
         LEFT JOIN card.wh_CommodityConfigDetail t6
                   ON t6.CommodityCode = t.CommodityCode AND t6.PrintLocation = t.PrintLocation AND
                      t6.CommonGroupCode = 'CM020.006'
         LEFT JOIN card.wh_CommodityConfigDetail t7
                   ON t7.CommodityCode = t.CommodityCode AND t7.PrintLocation = t.PrintLocation AND
                      t7.CommonGroupCode = 'CM020.007'
GROUP BY t.CommodityCode, c.Name, cm.CommonName, cm1.CommonName, cm2.CommonName, cm3.CommonName, c.BreadCrumbName
ORDER BY MAX(t.UpdatedAt) DESC
      """, nativeQuery = true)
   List<PrintMaterialExcel> getDataForExcel();

   List<PrintMaterialCommodityConfigDetail> findAllByPrintLocation(String printLocation);
   List<PrintMaterialCommodityConfigDetail> findAll();
   @Query("""
    SELECT d.commodityCode, d.printLocation
    FROM PrintMaterialCommodityConfigDetail d
    WHERE d.commodityCode IN :commodityCodes
""")
   List<Object[]> findPrintLocationByCommodityCodes(
           @Param("commodityCodes") List<String> commodityCodes
   );
   List<PrintMaterialCommodityConfigDetail> findByCommodityCodeInAndPrintLocationIn(
           List<String> commodityCodes,
           List<String> printLocations);
}


//huydq_11_08_25_end
