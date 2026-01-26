package com.smart.common.print_material.model.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PMCommodityConfigDetailDto {
    private Integer id;
    private String commodityCode;
    private String commodityCode52;
    private BigDecimal ratio; //huydq - SSV - 28/04 - fix bug cr
    private Integer ratioNumerator;
    private Integer ratioDenominator;
    private String commonGroupCode;
    private String commondityConfigCode;
    private String printLocation;
    private String personalizedPrintingMethod;
    private String keyMapping;

    public PMCommodityConfigDetailDto(Integer id, String commodityCode, String commodityCode52, BigDecimal ratio,
                                      String commonGroupCode, String commondityConfigCode, String printLocation,
                                      String personalizedPrintingMethod) {
        this.id = id;
        this.commodityCode = commodityCode;
        this.commodityCode52 = commodityCode52;
        this.ratio = ratio;
        this.commonGroupCode = commonGroupCode;
        this.commondityConfigCode = commondityConfigCode;
        this.printLocation = printLocation;
        this.personalizedPrintingMethod = personalizedPrintingMethod;
    }
    public PMCommodityConfigDetailDto(PMCommodityConfigDetailDto dataClone) {
        this.id = dataClone.getId();
        this.commodityCode = dataClone.getCommodityCode();
        this.commodityCode52 = dataClone.getCommodityCode52();
        this.ratio = dataClone.getRatio();
        this.ratioNumerator = dataClone.getRatioNumerator();
        this.ratioDenominator = dataClone.getRatioDenominator();
        this.commonGroupCode = dataClone.getCommonGroupCode();
        this.commondityConfigCode = dataClone.getCommondityConfigCode();
        this.printLocation = dataClone.getPrintLocation();
        this.personalizedPrintingMethod = dataClone.getPersonalizedPrintingMethod();
        this.keyMapping = dataClone.getKeyMapping();
    }
}