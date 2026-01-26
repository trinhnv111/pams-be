package com.smart.warehouse.model.dto;

import java.math.BigDecimal;

public interface WordDTO {
    String getCommodityCodeL2();
    BigDecimal getUnitPrice();
    Long getQuantityDelivered();
}

