package com.smart.transfer.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransferOrderDTOV2 {
    Integer id;
    Integer transferTypeId;
    Integer transferBaseId;
    String transferReason;
    Integer fromWarehouseId;
    Integer transferCardTypeId;
    Instant transferOrderDTG;
    Integer toWarehouseID;
    String organizationName;
    List<TransferDetailDTOV2> transferDetails;
}
