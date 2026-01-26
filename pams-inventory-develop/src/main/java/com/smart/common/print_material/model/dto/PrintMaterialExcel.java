package com.smart.common.print_material.model.dto;

import java.math.BigDecimal;

public interface PrintMaterialExcel {
    String getCommodityCode();                  // t.CommodityCode
    String getName();                           // c.Name
    String getPrintLocation();                  // t.PrintLocation
    String getCardGroup();                      // c.CardGroup
    String getCardIssuer();                      // c.CardIssuer
    String getLevel2CardHintCode();
    String getPersonalizedPrintingMethod();     // t.PersonalizedPrintingMethod

    String getHDSD_CommodityCode52();           // MAX(CASE WHEN t1.CommonGroupCode = 'CM020.001' THEN t1.CommodityCode52 END) AS HDSD_CommodityCode52
    BigDecimal getHDSD_Ratio();                     // MAX(CASE WHEN t1.CommonGroupCode = 'CM020.001' THEN t1.Ratio END) AS HDSD_Ratio
    BigDecimal getHDSD_RatioDenominator();          // MAX(CASE WHEN t1.CommonGroupCode = 'CM020.001' THEN t1.RatioDenominator END) AS HDSD_RatioDenominator

    String getPhongBi_CommodityCode52();        // MAX(CASE WHEN t2.CommonGroupCode = 'CM020.002' THEN t2.CommodityCode52 END) AS PhongBi_CommodityCode52
    BigDecimal getPhongBi_Ratio();                  // MAX(CASE WHEN t2.CommonGroupCode = 'CM020.002' THEN t2.Ratio END) AS PhongBi_Ratio
    BigDecimal getPhongBi_RatioDenominator();       // MAX(CASE WHEN t2.CommonGroupCode = 'CM020.002' THEN t2.RatioDenominator END) AS PhongBi_RatioDenominator

    String getCuonMucInThe_CommodityCode52();   // MAX(CASE WHEN t3.CommonGroupCode = 'CM020.003' THEN t3.CommodityCode52 END) AS CuonMucInThe_CommodityCode52
    BigDecimal getCuonMucInThe_Ratio();             // MAX(CASE WHEN t3.CommonGroupCode = 'CM020.003' THEN t3.Ratio END) AS CuonMucInThe_Ratio
    BigDecimal getCuonMucInThe_RatioDenominator();  // MAX(CASE WHEN t3.CommonGroupCode = 'CM020.003' THEN t3.RatioDenominator END) AS CuonMucInThe_RatioDenominator

    String getRuyBangCVV_CommodityCode52();     // MAX(CASE WHEN t4.CommonGroupCode = 'CM020.004' THEN t4.CommodityCode52 END) AS RuyBangCVV_CommodityCode52
    BigDecimal getRuyBangCVV_Ratio();               // MAX(CASE WHEN t4.CommonGroupCode = 'CM020.004' THEN t4.Ratio END) AS RuyBangCVV_Ratio
    BigDecimal getRuyBangCVV_RatioDenominator();    // MAX(CASE WHEN t4.CommonGroupCode = 'CM020.004' THEN t4.RatioDenominator END) AS RuyBangCVV_RatioDenominator

    String getTemBaoMatSoCVV_CommodityCode52(); // MAX(CASE WHEN t5.CommonGroupCode = 'CM020.005' THEN t5.CommodityCode52 END) AS TemBaoMatSoCVV_CommodityCode52
    BigDecimal getTemBaoMatSoCVV_Ratio();           // MAX(CASE WHEN t5.CommonGroupCode = 'CM020.005' THEN t5.Ratio END) AS TemBaoMatSoCVV_Ratio
    BigDecimal getTemBaoMatSoCVV_RatioDenominator(); // MAX(CASE WHEN t5.CommonGroupCode = 'CM020.005' THEN t5.RatioDenominator END) AS TemBaoMatSoCVV_RatioDenominator

    String getTemNiemPhong_CommodityCode52();   // MAX(CASE WHEN t6.CommonGroupCode = 'CM020.006' THEN t6.CommodityCode52 END) AS TemNiemPhong_CommodityCode52
    BigDecimal getTemNiemPhong_Ratio();             // MAX(CASE WHEN t6.CommonGroupCode = 'CM020.006' THEN t6.Ratio END) AS TemNiemPhong_Ratio
    BigDecimal getTemNiemPhong_RatioDenominator();  // MAX(CASE WHEN t6.CommonGroupCode = 'CM020.006' THEN t6.RatioDenominator END) AS TemNiemPhong_RatioDenominator

    String getHopDongGoi_CommodityCode52();     // MAX(CASE WHEN t7.CommonGroupCode = 'CM020.007' THEN t7.CommodityCode52 END) AS HopDongGoi_CommodityCode52
    BigDecimal getHopDongGoi_Ratio();               // MAX(CASE WHEN t7.CommonGroupCode = 'CM020.007' THEN t7.Ratio END) AS HopDongGoi_Ratio
    BigDecimal getHopDongGoi_RatioDenominator();    // MAX(CASE WHEN t7.CommonGroupCode = 'CM020.007' THEN t7.RatioDenominator END) AS HopDongGoi_RatioDenominator
}