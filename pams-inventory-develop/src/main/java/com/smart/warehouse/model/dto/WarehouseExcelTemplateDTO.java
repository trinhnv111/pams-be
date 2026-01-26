package com.smart.warehouse.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface WarehouseExcelTemplateDTO {
    String getCommodityCodeL2();
    String getContractNo();
    LocalDateTime getSignDate();
    String getSupplierName();
    String getProductName();
    String getCardType();
    String getUnit();
    BigDecimal getUnitPrice();
    Integer getQuantity();
    BigDecimal getTotalAmount();
    Integer getLockedQuantity();
    Integer getRequestLockQuantity();
}
