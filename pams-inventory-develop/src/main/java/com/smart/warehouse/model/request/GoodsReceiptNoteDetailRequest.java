package com.smart.warehouse.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import com.smart.common.enums.Status;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoodsReceiptNoteDetailRequest {
    Integer goodsReceiptNoteId;
    Integer assignmentId;
    Status status;
    Integer type;
    Integer supplierId;
    String supplierName;
    String assignmentNo;
    String assignmentCode;
    Integer assignmentProductId;
    LocalDateTime signDTG;
}