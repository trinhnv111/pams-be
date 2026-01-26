package com.smart.disposal_usage.model.dto;

import java.math.BigDecimal;

public interface IExportWarehouseDTO {
    String getCommodityCodeL1();

    String getCommodityNameL1();

    String getCommodityCodeL2();

    String getCommodityNameL2();

    String getCode();

    String getUpdatedDTG();

    String getUnit();

    String getTotal();

    String getUnitPrice();

    BigDecimal getTotalAmount();
}
