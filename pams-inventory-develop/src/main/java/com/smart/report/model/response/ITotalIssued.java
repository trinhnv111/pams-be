package com.smart.report.model.response;

import java.math.BigDecimal;

public interface ITotalIssued {
    String getCommodityCodeL2();
    BigDecimal getTotalQuantity();
    BigDecimal getTotalAmount();
}

