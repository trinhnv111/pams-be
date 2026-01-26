package com.smart.warehouse.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import com.smart.common.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoodsReceiptNoteRequest {
    String code;
    Integer contractId;
    String contractNo;
    Integer supplierId;
    String supplierName;
    Integer warehouseId;
    Status status;
    LocalDateTime goodsReceiptDTG;
    List<GoodsReceiptNoteDetailRequest> details;
}