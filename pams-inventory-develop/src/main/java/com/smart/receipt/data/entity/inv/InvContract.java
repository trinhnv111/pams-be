package com.smart.receipt.data.entity.inv;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "wh_Contract")
public class InvContract {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ContractID", nullable = false)
  private Long id;

  @Column(name = "OrganizationID")
  @Basic(fetch = FetchType.LAZY)
  private Integer organizationID;

  @Column(name = "InchangeEmployeeID")
  @Basic(fetch = FetchType.LAZY)
  private Integer inchangeEmployeeID;

  @Column(name = "ContractNoID")
  @Basic(fetch = FetchType.LAZY)
  private Integer contractNoID;

  @Size(max = 256)
  @Nationalized
  @Column(name = "Title", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String title;

  @Column(name = "ContractType")
  @Basic(fetch = FetchType.LAZY)
  private Integer contractType;

  @Column(name = "ContractForm")
  @Basic(fetch = FetchType.LAZY)
  private Integer contractForm;

  @Column(name = "SignedDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant signedDTG;

  @Column(name = "EffectiveDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant effectiveDTG;

  @Column(name = "IsAutoLiquidation")
  @Basic(fetch = FetchType.LAZY)
  private Boolean isAutoLiquidation;

  @Column(name = "ExpiredDay")
  @Basic(fetch = FetchType.LAZY)
  private Integer expiredDay;

  @Column(name = "ExpiredDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant expiredDTG;

  @Column(name = "HasHandover")
  @Basic(fetch = FetchType.LAZY)
  private Boolean hasHandover;

  @Column(name = "ExchangeRate", precision = 18, scale = 2)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal exchangeRate;

  @Column(name = "ParentID")
  @Basic(fetch = FetchType.LAZY)
  private Integer parentID;

  @Column(name = "RequestedDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant requestedDTG;

  @Column(name = "ApprovedDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant approvedDTG;

  @Column(name = "ApprovedEmployeeID")
  @Basic(fetch = FetchType.LAZY)
  private Integer approvedEmployeeID;

  @Column(name = "RequestedCancelDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant requestedCancelDTG;

  @Column(name = "ApprovedCancelDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant approvedCancelDTG;

  @Column(name = "ApprovedCancelEmployeeID")
  @Basic(fetch = FetchType.LAZY)
  private Integer approvedCancelEmployeeID;

  @Column(name = "LiquidationDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant liquidationDTG;

  @Column(name = "LiquidationAmount", precision = 18, scale = 2)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal liquidationAmount;

  @Nationalized
  @Lob
  @Column(name = "LiquidationContent")
  @Basic(fetch = FetchType.LAZY)
  private String liquidationContent;

  @Column(name = "RequestedLiquidationDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant requestedLiquidationDTG;

  @Column(name = "ApprovedLiquidationDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant approvedLiquidationDTG;

  @Column(name = "ApprovedLiquidationEmployeeID")
  @Basic(fetch = FetchType.LAZY)
  private Integer approvedLiquidationEmployeeID;

  @Column(name = "Status")
  @Basic(fetch = FetchType.LAZY)
  private Integer status;

  @Column(name = "Deleted")
  @Basic(fetch = FetchType.LAZY)
  private Integer deleted;

  @Column(name = "Version")
  @Basic(fetch = FetchType.LAZY)
  private Integer version;

  @Size(max = 256)
  @Column(name = "CreatedBy", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String createdBy;

  @Column(name = "CreatedDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant createdDTG;

  @Size(max = 50)
  @Column(name = "UpdatedBy", length = 50)
  @Basic(fetch = FetchType.LAZY)
  private String updatedBy;

  @Column(name = "UpdatedDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant updatedDTG;

  @Column(name = "InspectionDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant inspectionDTG;

  @Column(name = "PackageID")
  @Basic(fetch = FetchType.LAZY)
  private Integer packageID;

  @Size(max = 128)
  @Nationalized
  @Column(name = "ContractNo", length = 128)
  private String contractNo;

  @Column(name = "SignedBy")
  @Basic(fetch = FetchType.LAZY)
  private Integer signedBy;

  @Column(name = "AcceptanceDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant acceptanceDTG;

  @Column(name = "Warranty")
  @Basic(fetch = FetchType.LAZY)
  private Integer warranty;

  @Column(name = "OrganizationType")
  @Basic(fetch = FetchType.LAZY)
  private Integer organizationType;

  @Column(name = "Currency")
  @Basic(fetch = FetchType.LAZY)
  private Integer currency;

  @Column(name = "RepresentativeOrganizationID")
  @Basic(fetch = FetchType.LAZY)
  private Integer representativeOrganizationID;

  @Size(max = 256)
  @Nationalized
  @Column(name = "Comment", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String comment;

  @Column(name = "ContractPrice", precision = 20, scale = 4)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal contractPrice;

  @Column(name = "ContractPriceAfterAdjust", precision = 20, scale = 4)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal contractPriceAfterAdjust;

  @Size(max = 64)
  @Nationalized
  @Column(name = "SignedByName", length = 64)
  @Basic(fetch = FetchType.LAZY)
  private String signedByName;

  @Size(max = 128)
  @Nationalized
  @Column(name = "SignedPosition", length = 128)
  @Basic(fetch = FetchType.LAZY)
  private String signedPosition;

  @Column(name = "CostsType")
  @Basic(fetch = FetchType.LAZY)
  private Integer costsType;

  @Column(name = "Scope")
  @Basic(fetch = FetchType.LAZY)
  private Integer scope;

  @Size(max = 256)
  @Nationalized
  @Column(name = "ListScopeOrganization", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String listScopeOrganization;

  @Column(name = "IsPersonalTax")
  @Basic(fetch = FetchType.LAZY)
  private Boolean isPersonalTax;

  @Column(name = "AdvancesPrice", precision = 18, scale = 2)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal advancesPrice;

  @Column(name = "WarrantyPrice", precision = 18, scale = 2)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal warrantyPrice;

  @Size(max = 128)
  @Nationalized
  @Column(name = "WarrantyNote", length = 128)
  @Basic(fetch = FetchType.LAZY)
  private String warrantyNote;

  @Column(name = "TranferPrice", precision = 18, scale = 2)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal tranferPrice;

  @Size(max = 128)
  @Nationalized
  @Column(name = "TranferNote", length = 128)
  @Basic(fetch = FetchType.LAZY)
  private String tranferNote;

  @Column(name = "ExpiredDTGAfterAdjust")
  @Basic(fetch = FetchType.LAZY)
  private Instant expiredDTGAfterAdjust;

  @Column(name = "ContractTypeScope")
  @Basic(fetch = FetchType.LAZY)
  private Integer contractTypeScope;

  @Column(name = "WarrantyExpiredDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant warrantyExpiredDTG;

  @Column(name = "ContractRemainPrice", precision = 18, scale = 2)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal contractRemainPrice;

  @Size(max = 256)
  @Nationalized
  @Column(name = "Note", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String note;

  @Size(max = 100)
  @Nationalized
  @Column(name = "CustomerCode", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String customerCode;

  @Size(max = 1)
  @Column(name = "WarrantyType", length = 1)
  @Basic(fetch = FetchType.LAZY)
  private String warrantyType;

  @Column(name = "IsEditing")
  @Basic(fetch = FetchType.LAZY)
  private Boolean isEditing;

  @Column(name = "ContractGroup")
  @Basic(fetch = FetchType.LAZY)
  private Integer contractGroup;

  @Size(max = 15)
  @Nationalized
  @Column(name = "ProvinceCode", length = 15)
  @Basic(fetch = FetchType.LAZY)
  private String provinceCode;

  @Size(max = 512)
  @Column(name = "ListScopeEmployee", length = 512)
  @Basic(fetch = FetchType.LAZY)
  private String listScopeEmployee;

  @Column(name = "FrameAdvanceRemainPrice", precision = 18, scale = 2)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal frameAdvanceRemainPrice;

  @Column(name = "IsVirtualContract")
  @Basic(fetch = FetchType.LAZY)
  private Boolean isVirtualContract;

  @Column(name = "IsPaymentCenter")
  @Basic(fetch = FetchType.LAZY)
  private Boolean isPaymentCenter;

  @Size(max = 256)
  @Nationalized
  @Column(name = "AdvanceEmployeeCode", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String advanceEmployeeCode;

  @Size(max = 256)
  @Nationalized
  @Column(name = "AdvanceManagerCode", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String advanceManagerCode;

  @Size(max = 32)
  @Column(name = "GroupCostId", length = 32)
  @Basic(fetch = FetchType.LAZY)
  private String groupCostId;

  @Size(max = 256)
  @Nationalized
  @Column(name = "GroupCostName", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String groupCostName;

  @Size(max = 32)
  @Column(name = "CostId", length = 32)
  @Basic(fetch = FetchType.LAZY)
  private String costId;

  @Size(max = 256)
  @Nationalized
  @Column(name = "CostName", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String costName;

  @Column(name = "ContractService")
  @Basic(fetch = FetchType.LAZY)
  private Integer contractService;

  @Size(max = 256)
  @Nationalized
  @Column(name = "StatementCode", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String statementCode;

  @Size(max = 256)
  @Nationalized
  @Column(name = "StatementPaymentProgress", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String statementPaymentProgress;

  @Size(max = 256)
  @Nationalized
  @Column(name = "PaymentProgress", length = 256)
  @Basic(fetch = FetchType.LAZY)
  private String paymentProgress;

  @Column(name = "ContractorTax")
  @Basic(fetch = FetchType.LAZY)
  private Integer contractorTax;

  @Size(max = 255)
  @Nationalized
  @Column(name = "FirstVersionUser")
  @Basic(fetch = FetchType.LAZY)
  private String firstVersionUser;

  @Size(max = 255)
  @Nationalized
  @Column(name = "ContractVersionCode")
  @Basic(fetch = FetchType.LAZY)
  private String contractVersionCode;

  @Column(name = "ActiveEndDate")
  @Basic(fetch = FetchType.LAZY)
  private Instant activeEndDate;

  @Column(name = "StatusBackupCancel")
  @Basic(fetch = FetchType.LAZY)
  private Integer statusBackupCancel;

  @Size(max = 255)
  @Nationalized
  @Column(name = "Ld")
  @Basic(fetch = FetchType.LAZY)
  private String ld;

  @Size(max = 255)
  @Nationalized
  @Column(name = "Ktv")
  @Basic(fetch = FetchType.LAZY)
  private String ktv;

  @Size(max = 255)
  @Nationalized
  @Column(name = "Ksv")
  @Basic(fetch = FetchType.LAZY)
  private String ksv;

  @Size(max = 255)
  @Nationalized
  @Column(name = "ContactName")
  @Basic(fetch = FetchType.LAZY)
  private String contactName;

  @Size(max = 255)
  @Nationalized
  @Column(name = "ContactPhone")
  @Basic(fetch = FetchType.LAZY)
  private String contactPhone;

  @Size(max = 255)
  @Nationalized
  @Column(name = "ContactEmail")
  @Basic(fetch = FetchType.LAZY)
  private String contactEmail;

  @Column(name = "StatusGL")
  @Basic(fetch = FetchType.LAZY)
  private Integer statusGL;

  @Size(max = 225)
  @Nationalized
  @Column(name = "AssignedAccountingUserName", length = 225)
  @Basic(fetch = FetchType.LAZY)
  private String assignedAccountingUserName;

  @Column(name = "AssignedAccountingDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant assignedAccountingDTG;

  @Size(max = 225)
  @Nationalized
  @Column(name = "AssignedControllerUserName", length = 225)
  @Basic(fetch = FetchType.LAZY)
  private String assignedControllerUserName;

  @Column(name = "AssignedControllerDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant assignedControllerDTG;

  @Column(name = "AssignedAccountingDTGDue")
  @Basic(fetch = FetchType.LAZY)
  private Instant assignedAccountingDTGDue;

  @Column(name = "AssignedControllerDTGDue")
  @Basic(fetch = FetchType.LAZY)
  private Instant assignedControllerDTGDue;

  @Column(name = "PaymentForm")
  @Basic(fetch = FetchType.LAZY)
  private Integer paymentForm;

  @Column(name = "IsAutoLiquidationDone")
  @Basic(fetch = FetchType.LAZY)
  private Boolean isAutoLiquidationDone;

  @ColumnDefault("newid()")
  @Column(name = "EditVersion")
  @Basic(fetch = FetchType.LAZY)
  private UUID editVersion;

  @Column(name = "CustomerType")
  @Basic(fetch = FetchType.LAZY)
  private Integer customerType;

  @Column(name = "SupplierID")
  @Basic(fetch = FetchType.LAZY)
  private Integer supplierID;

  @Column(name = "DonViID")
  @Basic(fetch = FetchType.LAZY)
  private Integer donViID;

  @Column(name = "KhoiID")
  @Basic(fetch = FetchType.LAZY)
  private Integer khoiID;

  @Size(max = 128)
  @Column(name = "ParentList", length = 128)
  @Basic(fetch = FetchType.LAZY)
  private String parentList;

  @Column(name = "SourceContract")
  @Basic(fetch = FetchType.LAZY)
  private Integer sourceContract;

  @Column(name = "PrePaid", precision = 18, scale = 4)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal prePaid;

  @Column(name = "RemainingPrePaid", precision = 18, scale = 4)
  @Basic(fetch = FetchType.LAZY)
  private BigDecimal remainingPrePaid;

  @Column(name = "IsCentralizedPayment")
  @Basic(fetch = FetchType.LAZY)
  private Integer isCentralizedPayment;

  @Size(max = 100)
  @Nationalized
  @Column(name = "AdvancePaymentAccount", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String advancePaymentAccount;

  @Size(max = 100)
  @Nationalized
  @Column(name = "AdvancePaymentSupervisorAccount", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String advancePaymentSupervisorAccount;

  @Column(name = "ContractGroupFromDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant contractGroupFromDTG;

  @Column(name = "IsDVApproved")
  @Basic(fetch = FetchType.LAZY)
  private Integer isDVApproved;

  @Column(name = "IsKSVApproved")
  @Basic(fetch = FetchType.LAZY)
  private Integer isKSVApproved;

  @Column(name = "IsKTVApproved")
  @Basic(fetch = FetchType.LAZY)
  private Integer isKTVApproved;

  @Size(max = 100)
  @Nationalized
  @Column(name = "SendApproveBy", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String sendApproveBy;

  @Size(max = 100)
  @Nationalized
  @Column(name = "ApprovedBy", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String approvedBy;

  @Size(max = 100)
  @Nationalized
  @Column(name = "AccountantBy", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String accountantBy;

  @Column(name = "AccountantDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant accountantDTG;

  @Size(max = 100)
  @Nationalized
  @Column(name = "SurveyorBy", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String surveyorBy;

  @Column(name = "SurveyorDTG")
  @Basic(fetch = FetchType.LAZY)
  private Instant surveyorDTG;

  @Size(max = 100)
  @Nationalized
  @Column(name = "ApprovedCancelBy", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String approvedCancelBy;

  @Size(max = 100)
  @Nationalized
  @Column(name = "ApprovedLiquidateBy", length = 100)
  @Basic(fetch = FetchType.LAZY)
  private String approvedLiquidateBy;

  @Column(name = "Active")
  @Basic(fetch = FetchType.LAZY)
  private Integer active;

  @Column(name = "PayWithholdingTax")
  @Basic(fetch = FetchType.LAZY)
  private Integer payWithholdingTax;

  @Column(name = "valueType")
  @Basic(fetch = FetchType.LAZY)
  private Integer valueType;

  @Column(name = "rentalPeriod")
  @Basic(fetch = FetchType.LAZY)
  private Integer rentalPeriod;
}
