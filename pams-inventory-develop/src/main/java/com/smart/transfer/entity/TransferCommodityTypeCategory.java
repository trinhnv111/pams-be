package com.smart.transfer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;
import com.smart.common.enums.AssetType;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusConverter;

@Entity
@Table(name = "wh_CommodityTypeCategory")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_commodity_type_category", allocationSize = 2)
public class TransferCommodityTypeCategory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CommodityTypeCategoryID")
    private Integer commodityTypeCategoryId;

    @Column(name = "ParentID")
    private Integer parentId;

    @Column(name = "Code", length = 32)
    private String code;

    @Column(name = "Name", length = 256)
    private String name;

    @Column(name = "Level")
    private Integer level;

    @Column(name = "Type")
    private Integer type;

    @Column(name = "ReplateRuleCode", length = 256)
    private String replateRuleCode;

    @Column(name = "IsActive")
    private Boolean isActive;

    @Column(name = "IsBuyAll")
    private Boolean isBuyAll;

    @Column(name = "Unit", length = 256)
    private String unit;

    @Column(name = "SystemCode", length = 4)
    private String systemCode;

    @Column(name = "BreadCrumbCode", length = 512)
    private String breadCrumbCode;

    @Column(name = "ParentList", length = 128)
    private String parentList;

    @Column(name = "BreadCrumbName", length = 512)
    private String breadCrumbName;

    @Column(name = "IsRequireSerial")
    private Boolean isRequireSerial;

    @Column(name = "AssetType")
    @Convert(converter = StatusConverter.class)
    private AssetType assetType;

    @Column(name = "RootID")
    private Integer rootId;

    @Column(name = "Status")
    @Convert(converter = StatusConverter.class)
    private Status status;

    @Column(name = "properties")
    private Integer properties;

    @Column(name = "description", length = 256)
    private String description;

    @Column(name = "Reminiscent", length = 250)
    private String reminiscent;

    @Column(name = "NormLevelName", length = 255)
    private String normLevelName;

    @Column(name = "NormLevelCode", length = 255)
    private String normLevelCode;

    @Column(name = "BudgetUnitPrice", length = 255)
    private String budgetUnitPrice;

    @Column(name = "SpecializedField")
    private Integer specializedField;

    @Column(name = "TimeForLiquidationConsideration")
    private Integer timeForLiquidationConsideration;

    @Column(name = "CardGroup")
    public String cardGroup;

    @Column(name = "CardIssuer")
    public String cardIssuer;

    @Column(name = "ProductLine")
    public String productLine;


    @Column(name = "Department")
    public String department;

    @Column(name = "FeeCode")
    public String feeCode;

    @Column(name = "CardLine")
    public String cardLine;

    @Column(name = "NameCardPortal")
    public String nameCardPortal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentID", insertable = false, updatable = false)
    private TransferCommodityTypeCategory parent;

    @Size(max = 250)
    @Column(name = "CardRank", length = 250)
    @Nationalized
    private String cardRank;
    @Size(max = 250)
    @Column(name = "ProductTypeTE66", length = 250)
    @Nationalized
    private String productTypeTE66;

    @Size(max = 250)
    @Column(name = "CardRankTE66", length = 250)
    @Nationalized
    private String cardRankTE66;

    @Size(max = 250)
    @Column(name = "CardBlankTE66", length = 250)
    @Nationalized
    private String cardBlankTE66;

    @Size(max = 250)
    @Column(name = "BlankTypeTE66", length = 250)
    @Nationalized
    private String blankTypeTE66;
}