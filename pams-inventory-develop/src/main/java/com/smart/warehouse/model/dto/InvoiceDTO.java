package com.smart.warehouse.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.BaseDTO;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceDTO extends BaseDTO implements Serializable {
    Integer invoiceId;
    Integer goodsReceiptNoteId;
    String branchCode;
    String invoiceType;
    String invoiceNo;
    LocalDateTime invoiceDTG;
    String invoiceForm;
    String invoiceSerial;
    String supplierTaxCode;
    String supplierName;
    BigDecimal subtotalAmount;
    BigDecimal vatRate;
    BigDecimal vatAmount;
    BigDecimal additionalFee;
    BigDecimal totalAmount;
    Boolean isCommitment;
    String createdFullName;
}
