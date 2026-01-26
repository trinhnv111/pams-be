package com.smart.common.print_material.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wh_CommodityConfigDetail")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PrintMaterialCommodityConfigDetail{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "CommodityCode", length = 32)
    private String commodityCode;

    @Column(name = "CommodityCode52", length = 32)
    private String commodityCode52;

    @Column(name = "Ratio")
    private BigDecimal ratio; //huydq - SSV - 28/04 - fix bug cr

    @Column(name = "RatioNumerator")
    private Integer  ratioNumerator;

    @Column(name = "RatioDenominator")
    private Integer  ratioDenominator;

    @Column(name = "CommonGroupCode")
    private String commonGroupCode;

    @Column(name = "CommondityConfigCode")
    private String commondityConfigCode;

    @Column(name = "PrintLocation")
    private String printLocation;

    @Column(name = "UpdatedAt")
    private LocalDateTime updatedAt;
    @Column(name = "PersonalizedPrintingMethod")
    private String personalizedPrintingMethod;

}
