package com.smart.transfer.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransferDetailRequest {
    Integer transferDetailsId;
    Integer commodityTypeCategoryId;
    boolean includePrintedMaterials;
    List<TransferInventoryRequest> inventoryTransfers;
}
