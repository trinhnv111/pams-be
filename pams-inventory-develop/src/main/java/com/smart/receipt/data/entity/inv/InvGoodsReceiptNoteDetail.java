package com.smart.receipt.data.entity.inv;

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
@Table(name = "wh_GoodsReceiptNoteDetail")
public class InvGoodsReceiptNoteDetail {
  @Id
  @Column(name = "GoodsReceiptNoteDetailID", nullable = false)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "GoodsReceiptNoteID")
  private Long goodsReceiptNoteID;

  @Column(name = "AssignmentProductID")
  private Long assignmentProductId;


  @Column(name = "AssignmentID")
  private Long assignmentID;

  @Column(name = "Status")
  private Integer status;

  @Column(name = "Type")
  private Integer type;

  @Column(name = "Deleted")
  private Integer deleted;

  @Size(max = 250)
  @Nationalized
  @Column(name = "CreatedBy", length = 250)
  private String createdBy;

  @Column(name = "CreatedDTG")
  private Instant createdDTG;

  @Size(max = 250)
  @Nationalized
  @Column(name = "UpdatedBy", length = 250)
  private String updatedBy;

  @Column(name = "UpdatedDTG")
  private Instant updatedDTG;

  @Column(name = "SupplierID")
  private Integer supplierID;

  @Size(max = 300)
  @Nationalized
  @Column(name = "SupplierName", length = 300)
  private String supplierName;

  @Size(max = 300)
  @Nationalized
  @Column(name = "AssignmentNo", length = 300)
  private String assignmentNo;

  @Size(max = 50)
  @Nationalized
  @Column(name = "AssignmentCode", length = 50)
  private String assignmentCode;

  @Column(name = "SignDTG")
  private Instant signDTG;

  @Column(name = "Version")
  private Integer version;

  @Column(name = "QuantityReceived")
  private Integer quantityReceived;

  @Column(name = "UnitPriceReceived", precision = 18, scale = 4)
  private BigDecimal unitPriceReceived;

  @Column(name = "TotalAmount", precision = 18, scale = 4)
  private BigDecimal totalAmount;


}
