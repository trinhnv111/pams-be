package com.smart.report.model.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class IInventoryCurrentStock {
    private String commodityCodeL2;
    private BigDecimal quantity;
    private BigDecimal amount;
}


