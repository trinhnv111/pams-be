package com.smart.disposal_usage.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "wh_CommodityTypeCategory")
public class DisposalCommodityTypeCategory {
    @Id
    @Column(name = "CommodityTypeCategoryID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "Version")
    private Integer version;

    @Size(max = 256)
    @Column(name = "CreatedBy", length = 256)
    private String createdBy;

    @Column(name = "CreatedDTG")
    private Instant createdDTG;

    @Size(max = 50)
    @Column(name = "UpdatedBy", length = 50)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private Instant updatedDTG;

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

    // Nhóm thẻ
    @Size(max = 50)
    @Nationalized
    @Column(name = "CardGroup", length = 50)
    private String cardGroup;

//  @ManyToOne(fetch = FetchType.LAZY)
//  @JoinColumn(name = "CardGroup", insertable = false, updatable = false)
//  private InvCommon cardGroupEntity;

    // Toor chuc phat hanh
    @Size(max = 50)
    @Nationalized
    @Column(name = "CardIssuer", length = 50)
    private String cardIssuer;

//  @ManyToOne(fetch = FetchType.LAZY)
//  @JoinColumn(name = "CardIssuer", insertable = false, updatable = false)
//  private InvCommon cardIssuerEntity;

    // Dong SP
    @Size(max = 50)
    @Nationalized
    @Column(name = "ProductLine", length = 50)
    private String productLine;

//  @ManyToOne(fetch = FetchType.LAZY)
//  @JoinColumn(name = "ProductLine", insertable = false, updatable = false)
//  private InvCommon productLineEntity;

    // Hạng thẻ
    @Size(max = 50)
    @Nationalized
    @Column(name = "CardRank", length = 50)
    private String cardRank;

//  @ManyToOne(fetch = FetchType.LAZY)
//  @JoinColumn(name = "CardRank", insertable = false, updatable = false)
//  private InvCommon cardRankEntity;

    @Size(max = 255)
    @Column(name = "FeeCode", length = 255)
    private String feeCode;

    @Size(max = 255)
    @Column(name = "department", length = 255)
    private String department;

    @Size(max = 255)
    @Column(name = "NameCardPortal", length = 255)
    private String nameCardPortal;

    @Size(max = 50)
    @Column(name = "KeyRule", length = 50)
    private String keyRule;
}