package com.smart.report.model.response;

import java.math.BigDecimal;

public interface IPeriodReceived {
    String getCommodityCodeL2();
    BigDecimal getQuantity();
    BigDecimal getAmount();
}

