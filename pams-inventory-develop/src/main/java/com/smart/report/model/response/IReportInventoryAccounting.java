package com.smart.report.model.response;

import java.math.BigDecimal;

public interface IReportInventoryAccounting {
    Integer getCommodityTypeCategoryID();
    Integer getWareHouseID();
    String getWarehouseCode();
    String getWarehouseName();

    String getCommodityCodeL1();
    String getCommodityNameL1();
    String getCommodityCodeL2();
    String getCommodityNameL2();
    String getUnit(); //lay trong commodityTypeCategory
    BigDecimal getUnitPrice();
    Integer getQuantity();
    BigDecimal getTotalAmount();

}
