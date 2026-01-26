package com.smart.transfer.model.request;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferOrderDTO {
    private Integer transferTypeId;
    private Integer transferBaseId;
    private String transferReason;
    private Integer fromWarehouseId;
    private Integer transferCardTypeId;
    private Instant transferOrderDTG;
    private Integer toWarehouseID;
    private String organizationName;
}
