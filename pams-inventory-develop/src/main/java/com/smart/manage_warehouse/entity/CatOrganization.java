package com.smart.manage_warehouse.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "wh_Organization")
public class CatOrganization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OrganizationID", nullable = false)
    private Integer id;

    @Column(name = "ParentID")
    private Integer parentID;

    @Size(max = 256)
    @Nationalized
    @Column(name = "Code", length = 256)
    private String code;

    @Size(max = 256)
    @Nationalized
    @Column(name = "Name", length = 256)
    private String name;

    @Size(max = 512)
    @Nationalized
    @Column(name = "Description", length = 512)
    private String description;

    @Column(name = "CreatedDTG")
    private Instant createdDTG;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CreatedBy", length = 256)
    private String createdBy;

    @Column(name = "UpdatedDTG")
    private Instant updatedDTG;

    @Size(max = 256)
    @Nationalized
    @Column(name = "UpdatedBy", length = 256)
    private String updatedBy;

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "Version")
    private Integer version;

    @Column(name = "RuleID")
    private Integer ruleID;

    @Column(name = "Priority")
    private Integer priority;

    @Column(name = "ZoneID")
    private Integer zoneID;

    @Column(name = "CommitteeID")
    private Integer committeeID;

    @Column(name = "DispatchEmployeeRuleID")
    private Integer dispatchEmployeeRuleID;

    @Size(max = 256)
    @Nationalized
    @Column(name = "OfficeID", length = 256)
    private String officeID;

    @Column(name = "Type")
    private Integer type;

    @Column(name = "AutomationType")
    private Integer automationType;

    @Size(max = 512)
    @Nationalized
    @Column(name = "Address", length = 512)
    private String address;

    @Column(name = "Province")
    private Integer province;

    @Size(max = 512)
    @Nationalized
    @Column(name = "BranchEmail", length = 512)
    private String branchEmail;

    @Size(max = 255)
    @Nationalized
    @Column(name = "Representative")
    private String representative;

    @Column(name = "RegionID")
    private Integer regionID;

    @Column(name = "AreaID")
    private Integer areaID;

    @Column(name = "Active")
    private Boolean active;

    @Size(max = 64)
    @Nationalized
    @Column(name = "TempOrganizationID", length = 64)
    private String tempOrganizationID;

    @Column(name = "DisplayOrder")
    private Integer displayOrder;

    @Column(name = "EffectiveStartDTG")
    private LocalDate effectiveStartDTG;

    @Size(max = 64)
    @Column(name = "Fax", length = 64)
    private String fax;

    @Size(max = 16)
    @Column(name = "Phone", length = 16)
    private String phone;

    @Size(max = 16)
    @Column(name = "Mobile", length = 16)
    private String mobile;

    @Size(max = 512)
    @Nationalized
    @Column(name = "BreadCrumb", length = 512)
    private String breadCrumb;

    @Size(max = 128)
    @Column(name = "ParentList", length = 128)
    private String parentList;

    @Column(name = "\"Level\"")
    private Integer level;

    @Column(name = "ParentActive")
    private Boolean parentActive;

    @Size(max = 256)
    @Column(name = "CodeGL", length = 256)
    private String codeGL;

    @Size(max = 64)
    @Nationalized
    @Column(name = "HRIS_OrganizationID", length = 64)
    private String hrisOrganizationid;

    @Column(name = "DonViID")
    private Integer donViID;

    @Column(name = "KhoiID")
    private Integer khoiID;

    @Column(name = "DonViQLTSID")
    private Integer donViQLTSID;

    @Column(name = "HRIS_Org_Level_Manage")
    private Integer hrisOrgLevelManage;

    @Size(max = 64)
    @Column(name = "CodeGL_KeToanNoiBo", length = 64)
    private String codeglKetoannoibo;

    @Size(max = 8)
    @Column(name = "CodeGL_Account1", length = 8)
    private String codeglAccount1;

    @Size(max = 8)
    @Column(name = "CodeGL_Account2", length = 8)
    private String codeglAccount2;

    @Size(max = 8)
    @Column(name = "CodeGL_Account3", length = 8)
    private String codeglAccount3;

    @Size(max = 8)
    @Column(name = "CodeGL_Account4", length = 8)
    private String codeglAccount4;

    @Size(max = 8)
    @Column(name = "Budget_Group", length = 8)
    private String budgetGroup;

}