package com.smart.common.print_material.model.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Builder
@Getter
@Setter
@NoArgsConstructor
public class PMCommodityTypeCategoryDto {
    private String name;
    private String code;
    private String printLocation;
    private String cardGroup;
    private String cardIssuer;
    private String level2CardHintCode;
    private String personalizedPrintingMethod;
    public PMCommodityTypeCategoryDto(String name, String code){
        this.name = name;
        this.code = code;
    }
    public PMCommodityTypeCategoryDto(String name, String code, String printLocation,
                                      String cardGroup, String cardIssuer, String level2CardHintCode,
                                      String personalizedPrintingMethod){
        this.name = name;
        this.code = code;
        this.printLocation = printLocation;
        this.personalizedPrintingMethod = personalizedPrintingMethod;
        this.cardGroup = cardGroup;
        this.cardIssuer = cardIssuer;
        this.level2CardHintCode = level2CardHintCode;
    }
}

