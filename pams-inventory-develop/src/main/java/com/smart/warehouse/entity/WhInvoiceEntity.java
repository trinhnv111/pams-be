package com.smart.warehouse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "wh_Invoice")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class WhInvoiceEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "InvoiceID")
    private Integer invoiceId;

    @Column(name = "GoodsReceiptNoteID")
    private Integer goodsReceiptNoteId;

    @Column(name = "BranchCode", length = 50)
    private String branchCode;

    @Column(name = "InvoiceType", length = 50)
    private String invoiceType;

    @Column(name = "InvoiceNo", length = 50)
    private String invoiceNo;

    @Column(name = "InvoiceDTG")
    private LocalDateTime invoiceDTG;

    @Column(name = "InvoiceForm", length = 50)
    private String invoiceForm;

    @Column(name = "InvoiceSerial", length = 50)
    private String invoiceSerial;

    @Column(name = "SupplierTaxCode", length = 50)
    private String supplierTaxCode;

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

    @Column(name = "CreatedFullName", length = 256)
    private String createdFullName;

}