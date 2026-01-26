package com.smart.transfer.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransferInventoryRequest {
    Integer inventoryId;
    String contractNo;
    String assignmentCode;
    Integer transferQuantity;
}
