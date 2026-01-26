package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DCInventoryTransferBaseErrorResponse {
    private Integer warehouseID;
    private String supplierName;
    private Integer supplierID;
    private String commodityCodeL2;
    private String commodityNameL2;
    private String nameCardPortal;
    private Long totalRemainQuantity;
    private String warehouseName;
    private String transferBaseError;
    private String inventoryIds;
    private String totalRemainQuantityByInventoryIds;
    private BigDecimal totalFee;

}
