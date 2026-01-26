package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DCInventoryBySupplierResponse {
    private String supplierName;
    private Integer supplierID;
    private String commodityCodeL2;
    private String commodityNameL2;
    private String nameCardPortal;
    private Long totalRemainQuantity;
    private String TransferBaseError;
}
