package com.smart.warehouse.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.BaseDTO;
import com.smart.common.enums.Status;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoodsReceiptNoteDTO extends BaseDTO implements Serializable {
    Integer goodsReceiptNoteId;
    String code;
    Integer contractId;
    String contractNo;
    Integer supplierId;
    String supplierName;
    Integer warehouseId;
    String warehouseName;
    String warehouseCode;
    Status status;
    Integer createdById;
    String createdByCode;
    LocalDateTime goodsReceiptDTG;
    Integer totalContractQuantity;
    Integer totalImportedQuantity;
    Integer remainingQuantity;
    Integer saveDraft;
    LocalDateTime approverDTG;
    String approverBy;
    String approverFullName;
    String createdFullName;
    String createTableUser;
    String digitalOperationCardServiceCenterUser;
    List<InvoiceDTO> invoices = new ArrayList<>();
    List<GoodsReceiptNoteDetailDTO> goodsReceiptNoteDetails = new ArrayList<>();
}
