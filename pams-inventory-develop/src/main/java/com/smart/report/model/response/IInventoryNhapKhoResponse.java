package com.smart.report.model.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class IInventoryNhapKhoResponse {

    private String commodityCodeL2;
    private String commodityNameL2;
    private Integer warehouseId;
    private BigDecimal quantityReceived;
    private BigDecimal totalAmount;

}
