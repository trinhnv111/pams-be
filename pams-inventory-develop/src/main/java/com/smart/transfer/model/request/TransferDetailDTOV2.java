package com.smart.transfer.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransferDetailDTOV2 {

    Integer transferDetailId;
    Integer commodityTypeCategoryId;
    String receivingUnits;
    String costReceivingUnits;
    String issueDate;
    String inventoryTag;
}
