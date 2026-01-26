package com.smart.manage_warehouse.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.ApprovalStatusConverter;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusConverter;

@Entity
@Table(name = "wh_CommodityTypeCategory")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_commodity_type_category", allocationSize = 2)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CatCommodityTypeCategory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CommodityTypeCategoryID")
    @ToString.Include
    private Integer commodityTypeCategoryId;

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
    private String breadcrumbCode;

    @Size(max = 128)
    @Column(name = "ParentList", length = 128)
    private String parentList;

    @Size(max = 512)
    @Nationalized
    @Column(name = "BreadCrumbName", length = 512)
    private String breadcrumbName;

    @Column(name = "IsRequireSerial")
    private Boolean isRequireSerial;

    @Column(name = "AssetType")
    private Integer assetType;

    @Column(name = "RootID")
    private Integer rootID;

    @Column(name = "Status")
    @Convert(converter = StatusConverter.class)
    private Status status;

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

    @Column(name = "CardGroup")
    private String cardGroup;

    @Column(name = "CardIssuer")
    private String cardIssuer;

    @Column(name = "ProductLine")
    private String productLine;

    @Column(name = "Department")
    private String department;

    @Column(name = "FeeCode")
    public String feeCode;

    @Column(name = "CardLine")
    private String cardLine;

    @Column(name = "NameCardPortal")
    public String nameCardPortal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentID", insertable = false, updatable = false)
    private CatCommodityTypeCategory parent;

    @Column(name = "CardRank")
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

    @Column(name = "PersonalizedPrintingMethod")
    private String personalizedPrintingMethod;

    @Column(name = "PersonalizedPrintingLocation")
    private String personalizedPrintingLocation;

    @Column(name = "ShortCommodityName")
    private String shortCommodityName;

    @Column(name = "Level2CardHintCode")
    private String level2CardHintCode;

    @Column(name = "Approval_status")
    @Convert(converter = ApprovalStatusConverter.class)
    private ApprovalStatus approvalStatus;

    @Size(max = 50)
    @Column(name = "KeyRule", length = 50)
    private String keyRule;
}