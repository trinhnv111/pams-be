package com.smart.receipt.data.entity.inv;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "wh_AssignmentProduct")
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvAssignmentProduct {

  @Id
  @Column(name = "Id", nullable = false)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "AssignmentProductID", nullable = false)
  private Long assignmentProductId;

  @Column(name = "AssignmentID")
  private Long assignmentId;

  @Column(name = "ContractProductID")
  private Long contractProductID;

  @Column(name = "ProductType")
  private Long productType;

  @Column(name = "CommodityTypeCategoryIDL1")
  private Long commodityTypeCategoryIDL1;

  @Size(max = 1024)
  @Nationalized
  @Column(name = "CommodityNameL1", length = 1024)
  private String commodityNameL1;

  @Size(max = 256)
  @Nationalized
  @Column(name = "CommodityCodeL1", length = 256)
  private String commodityCodeL1;

  @Column(name = "CommodityTypeCategoryIDL2")
  private Long commodityTypeCategoryIDL2;

  @Size(max = 1024)
  @Nationalized
  @Column(name = "CommodityNameL2", length = 1024)
  private String commodityNameL2;

  @Size(max = 256)
  @Nationalized
  @Column(name = "CommodityCodeL2", length = 256)
  private String commodityCodeL2;

  @Size(max = 512)
  @Nationalized
  @Column(name = "AssetCode", length = 512)
  private String assetCode;

  @Size(max = 512)
  @Nationalized
  @Column(name = "AssetName", length = 512)
  private String assetName;

  @Column(name = "TotalQuantity")
  private BigDecimal totalQuantity;

  @Column(name = "UnitPrice", precision = 18, scale = 4)
  private BigDecimal unitPrice;

  @Column(name = "VAT", precision = 18, scale = 4)
  private BigDecimal vat;

  @Size(max = 256)
  @Nationalized
  @Column(name = "AgencyName", length = 256)
  private String agencyName;

  @Column(name = "YearOfManufacturer")
  private Integer yearOfManufacturer;

  @Size(max = 256)
  @Nationalized
  @Column(name = "Manufacturer", length = 256)
  private String manufacturer;

  @Column(name = "WarrantyStartDTG")
  private Instant warrantyStartDTG;

  @Column(name = "WarrantyEndDTG")
  private Instant warrantyEndDTG;

  @Column(name = "WarrantyTime")
  private Integer warrantyTime;

  @Size(max = 512)
  @Nationalized
  @Column(name = "Address", length = 512)
  private String address;

  @Size(max = 128)
  @Nationalized
  @Column(name = "PhoneNumber", length = 128)
  private String phoneNumber;

  @Size(max = 256)
  @Nationalized
  @Column(name = "SystemCode", length = 256)
  private String systemCode;

  @Column(name = "WarrantyForm")
  private Integer warrantyForm;

  @Column(name = "Quantity")
  private Integer quantity;

  @Nationalized
  @Lob
  @Column(name = "SerialNumber")
  private String serialNumber;

  @Column(name = "Status")
  private Integer status;

  @Column(name = "Deleted")
  private Integer deleted;

  @Column(name = "Version")
  private Integer version;

  @Size(max = 256)
  @Nationalized
  @Column(name = "CreatedBy", length = 256)
  private String createdBy;

  @Column(name = "CreatedDTG")
  private Instant createdDTG;

  @Size(max = 256)
  @Nationalized
  @Column(name = "UpdatedBy", length = 256)
  private String updatedBy;

  @Column(name = "UpdatedDTG")
  private Instant updatedDTG;

  @Column(name = "IsEnough")
  private Boolean isEnough;

  @Size(max = 50)
  @Nationalized
  @Column(name = "GoodsReceiptNoteCode", length = 50)
  private String goodsReceiptNoteCode;

  @Transient
  private Long totalAmount;

  @Transient
  private String commodityTypeCategoryName;

  @Transient
  private String commodityTypeCategoryCode;

  @Transient
  private String commodityTypeCategoryCodeLv2;

  @Transient
  private Long quantityImported;

  @Transient
  private String supplierName;

  @Transient
  private Long supplierId;

  @Transient
  private String assignmentNumber;

}
