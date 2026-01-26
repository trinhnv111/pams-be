package com.smart.warehouse.entity;

import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.ApprovalStatusConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;
import com.smart.common.enums.AssetType;
import com.smart.common.enums.Status;
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "wh_CommodityTypeCategory")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_commodity_type_category", allocationSize = 2)
public class WhCommodityTypeCategoryEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CommodityTypeCategoryID")
    private Long  commodityTypeCategoryId;

    @Column(name = "ParentID")
    private Long parentId;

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
    @Enumerated(EnumType.ORDINAL)
    private AssetType assetType;

    @Column(name = "RootID")
    private Integer rootId;

    @Column(name = "Status")
    @Enumerated(EnumType.ORDINAL)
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentID", insertable = false, updatable = false)
    private WhCommodityTypeCategoryEntity parent;
    @Column(name = "NameCardPortal")
    public String nameCardPortal;
    @Column(name = "Approval_status")
    @Convert(converter = ApprovalStatusConverter.class)
    private ApprovalStatus approvalStatus;
}