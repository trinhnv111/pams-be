package com.smart.warehouse.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.BaseDTO;
import com.smart.common.enums.Status;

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
public class GoodsReceiptNoteDetailDTO extends BaseDTO implements Serializable {
    Integer goodsReceiptNoteDetailId;
    Integer goodsReceiptNoteId;
    Integer assignmentId;
    Status status;
    Integer type;
    Integer supplierId;
    String supplierName;
    String assignmentNo;
    String assignmentCode;
    LocalDateTime signDTG;
    Integer quantityReceived;
    BigDecimal unitPriceReceived;
    BigDecimal totalAmount;

    Integer commodityTypeCategoryIdL1;
    Integer commodityTypeCategoryIdL2;
    String commodityCodeL1;
    String commodityCodeL2;
    String commodityNameL1;
    String commodityNameL2;
    Integer quantity;
    BigDecimal unitPrice;
    BigDecimal vat;
    Integer assignmentProductId;

}
