package com.smart.report.model.response;

import java.math.BigDecimal;

public interface ITotalReceived {
    String getCommodityCodeL2();
    BigDecimal getTotalQuantity();
    BigDecimal getTotalAmount();
}

