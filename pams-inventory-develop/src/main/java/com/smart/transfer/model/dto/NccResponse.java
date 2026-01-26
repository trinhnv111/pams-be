package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NccResponse {
    private String supplierName;
    private Integer quantity;
    private Integer supplierID;

    public NccResponse(DcTransferDetailsV2DTO.getListNccResponse interfaceResp) {
        this.supplierID = interfaceResp.getSupplierID();
        this.quantity = interfaceResp.getQuantity();
        this.supplierName = interfaceResp.getSupplierName();
    }
}
