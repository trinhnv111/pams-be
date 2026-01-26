package com.smart.common.print_material.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "wh_CommodityTypeCategory")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PrintMaterialCommodityTypeCategory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CommodityTypeCategoryID")
    private Integer commodityTypeCategoryId;

    @Column(name = "Code", length = 32)
    private String code;

    @Column(name = "Name", length = 256)
    private String name;

    @Column(name = "Level")
    private Integer level;

    @Column(name = "CardGroup")
    public String cardGroup;

    @Column(name = "CardIssuer")
    public String cardIssuer;

    @Column(name = "BreadCrumbCode", length = 512)
    private String breadCrumbCode;

}
