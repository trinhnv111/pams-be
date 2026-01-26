package com.smart.warehouse.model.dto;

import java.time.LocalDateTime;

public interface WarehouseWorldTemplateDTO {
    String getCode();
    Integer getQuantityReceived();
    String getSupplierName();
    String getCommodityNameL1();
    String getCommodityNameL2();
    LocalDateTime getSignDTG();
}
