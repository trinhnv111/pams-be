package com.smart.warehouse_return.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;

@Getter
@Setter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table(name = "wh_CommodityTypeCategory")
public class RrCommodityTypeCategory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CommodityTypeCategoryID", nullable = false)
    private Integer id;

    @Column(name = "ParentID")
    private Integer parentID;

    @Size(max = 32)
    @Column(name = "Code", length = 32)
    private String code;

    @Size(max = 256)
    @Nationalized
    @Column(name = "Name", length = 256)
    private String name;

    @Column(name = "Level")
    private Integer level;

    @Column(name = "Type")
    private Integer type;

    @Size(max = 256)
    @Column(name = "ReplateRuleCode", length = 256)
    private String replateRuleCode;

    @Column(name = "IsActive")
    private Boolean isActive;

    @Column(name = "IsBuyAll")
    private Boolean isBuyAll;

    @Size(max = 256)
    @Nationalized
    @Column(name = "Unit", length = 256)
    private String unit;

    @Size(max = 4)
    @Nationalized
    @Column(name = "SystemCode", length = 4)
    private String systemCode;

    @Size(max = 512)
    @Nationalized
    @Column(name = "BreadCrumbCode", length = 512)
    private String breadCrumbCode;

    @Size(max = 128)
    @Column(name = "ParentList", length = 128)
    private String parentList;

    @Size(max = 512)
    @Nationalized
    @Column(name = "BreadCrumbName", length = 512)
    private String breadCrumbName;

    @Column(name = "IsRequireSerial")
    private Boolean isRequireSerial;

    @Column(name = "AssetType")
    private Integer assetType;

    @Column(name = "RootID")
    private Integer rootID;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "properties")
    private Integer properties;

    @Size(max = 256)
    @Nationalized
    @Column(name = "description", length = 256)
    private String description;

    @Size(max = 250)
    @Nationalized
    @Column(name = "Reminiscent", length = 250)
    private String reminiscent;

    @Size(max = 255)
    @Nationalized
    @Column(name = "NormLevelName")
    private String normLevelName;

    @Size(max = 255)
    @Nationalized
    @Column(name = "NormLevelCode")
    private String normLevelCode;

    @Size(max = 255)
    @Nationalized
    @Column(name = "BudgetUnitPrice")
    private String budgetUnitPrice;

    @Column(name = "SpecializedField")
    private Integer specializedField;

    @Column(name = "TimeForLiquidationConsideration")
    private Integer timeForLiquidationConsideration;

    @Size(max = 50)
    @Nationalized
    @Column(name = "CardGroup", length = 50)
    private String cardGroup;

    @Size(max = 50)
    @Nationalized
    @Column(name = "CardIssuer", length = 50)
    private String cardIssuer;

    @Size(max = 50)
    @Nationalized
    @Column(name = "ProductLine", length = 50)
    private String productLine;

    @Size(max = 50)
    @Nationalized
    @Column(name = "CardRank", length = 50)
    private String cardRank;

    @Size(max = 255)
    @Column(name = "Department")
    private String department;

    @Size(max = 255)
    @Column(name = "FeeCode")
    private String feeCode;

    @Size(max = 255)
    @Column(name = "CardLine")
    private String cardLine;

    @Column(name = "NameCardPortal")
    public String nameCardPortal;

    @Column(name = "ProductTypeTE66")
    public String productTypeTE66;
}