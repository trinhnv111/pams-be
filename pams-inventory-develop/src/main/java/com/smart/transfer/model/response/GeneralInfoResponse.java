package com.smart.transfer.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GeneralInfoResponse {
    private List<InvCommonDto> transferCardType;
//    private List<InvCommonDto> transferType;
    private List<InvCommonDto> transferBase;
    private List<InvWarehouseDTO> warehouseID;
}
