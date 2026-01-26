package com.smart.receipt.data.entity.inv;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "con_Supplier")
public class InvConSupplier {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "SupplierID", nullable = false)
  private Integer id;

  @Size(max = 128)
  @Column(name = "SupplierCode", length = 128)
  private String supplierCode;

  @Size(max = 512)
  @Nationalized
  @Column(name = "SupplierName", length = 512)
  private String supplierName;

  @Size(max = 128)
  @Column(name = "SupplierTaxNo", length = 128)
  private String supplierTaxNo;

  @Size(max = 512)
  @Nationalized
  @Column(name = "SupplierAddress", length = 512)
  private String supplierAddress;

  @Size(max = 64)
  @Column(name = "AccountNo", length = 64)
  private String accountNo;

  @Size(max = 256)
  @Nationalized
  @Column(name = "ContactName", length = 256)
  private String contactName;

  @Size(max = 128)
  @Column(name = "ContactEmail", length = 128)
  private String contactEmail;

  @Size(max = 128)
  @Column(name = "ContactPhone", length = 128)
  private String contactPhone;

  @Size(max = 256)
  @Nationalized
  @Column(name = "Note", length = 256)
  private String note;

  @Column(name = "Status")
  private Integer status;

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

  @Size(max = 256)
  @Nationalized
  @Column(name = "BankName", length = 256)
  private String bankName;

  @Column(name = "SupplierType")
  private Integer supplierType;

  @Size(max = 64)
  @Column(name = "IDCard", length = 64)
  private String iDCard;

  @Size(max = 64)
  @Column(name = "BankCode", length = 64)
  private String bankCode;

  @Column(name = "CustomerType")
  private Integer customerType;

  @Column(name = "IdentificationType")
  private Integer identificationType;

  @Column(name = "ExpirationDate")
  private Instant expirationDate;

  @Column(name = "StartDate")
  private Instant startDate;

  @Column(name = "EndDate")
  private Instant endDate;

  @Column(name = "Active")
  private Integer active;

  @Size(max = 100)
  @Nationalized
  @Column(name = "ApprovedBy", length = 100)
  private String approvedBy;

  @Column(name = "ApprovedDTG")
  private Instant approvedDTG;

  @Size(max = 100)
  @Nationalized
  @Column(name = "AccountantBy", length = 100)
  private String accountantBy;

  @Column(name = "AccountantDTG")
  private Instant accountantDTG;

  @Size(max = 100)
  @Nationalized
  @Column(name = "SurveyorBy", length = 100)
  private String surveyorBy;

  @Column(name = "SurveyorDTG")
  private Instant surveyorDTG;

  @Column(name = "VersionSupplier")
  private Integer versionSupplier;

  @Size(max = 100)
  @Nationalized
  @Column(name = "DocumentNumber", length = 100)
  private String documentNumber;

  @Size(max = 4000)
  @Nationalized
  @Column(name = "Description", length = 4000)
  private String description;

  @Size(max = 64)
  @Column(name = "SupplierAbbreviatedName", length = 64)
  private String supplierAbbreviatedName;

  @Column(name = "FlowId")
  private Integer flowId;

  @Column(name = "IsDVApproved")
  private Integer isDVApproved;

  @Column(name = "IsKSVApproved")
  private Integer isKSVApproved;

  @Column(name = "IsKTVApproved")
  private Integer isKTVApproved;

  @Size(max = 100)
  @Nationalized
  @Column(name = "SendApproveBy", length = 100)
  private String sendApproveBy;
}
