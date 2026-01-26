package com.smart.receipt.data.entity.inv;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "wh_Invoice")
public class InvInvoice {
  @Id
  @Column(name = "InvoiceID", nullable = false)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @JsonIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "GoodsReceiptNoteID")
  private InvGoodsReceiptNote goodsReceiptNoteID;

  @Size(max = 50)
  @Nationalized
  @Column(name = "BranchCode", length = 50)
  private String branchCode;

  @Size(max = 50)
  @Nationalized
  @Column(name = "InvoiceType", length = 50)
  private String invoiceType;

  @Size(max = 50)
  @Nationalized
  @Column(name = "InvoiceNo", length = 50)
  private String invoiceNo;

  @Column(name = "InvoiceDTG")
  private Instant invoiceDTG;

  @Size(max = 50)
  @Nationalized
  @Column(name = "InvoiceForm", length = 50)
  private String invoiceForm;

  @Size(max = 50)
  @Nationalized
  @Column(name = "InvoiceSerial", length = 50)
  private String invoiceSerial;

  @Size(max = 50)
  @Nationalized
  @Column(name = "SupplierTaxCode", length = 50)
  private String supplierTaxCode;

  @Size(max = 500)
  @Nationalized
  @Column(name = "SupplierName", length = 500)
  private String supplierName;

  @Column(name = "SubtotalAmount", precision = 18, scale = 4)
  private BigDecimal subtotalAmount;

  @Column(name = "VATRate", precision = 18, scale = 4)
  private BigDecimal vatRate;

  @Column(name = "VATAmount", precision = 18, scale = 4)
  private BigDecimal vatAmount;

  @Column(name = "AdditionalFee", precision = 18, scale = 4)
  private BigDecimal additionalFee;

  @Column(name = "TotalAmount", precision = 18, scale = 4)
  private BigDecimal totalAmount;

  @Column(name = "IsCommitment")
  private Boolean isCommitment;

  @Column(name = "Status")
  private Integer status;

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

  @Column(name = "Version")
  private Integer version;

  @Column(name = "Deleted")
  private Integer deleted;

  @Size(max = 256)
  @Nationalized
  @Column(name = "CreatedFullName", length = 256)
  private String createdFullName;
}
