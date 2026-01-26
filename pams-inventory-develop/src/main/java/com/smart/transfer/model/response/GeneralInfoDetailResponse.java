package com.smart.transfer.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GeneralInfoDetailResponse {
    private Integer transferCardTypeId;
    private Integer transferTypeId;
    private Integer transferBaseId;
    private String transferReason;
    private Integer fromWarehouseID;
    private Integer toWarehouseID;
    private String organizationName;
    private LocalDateTime createdDTG;
}
