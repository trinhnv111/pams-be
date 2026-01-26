package com.smart.transfer.model.dto;

import java.time.LocalDateTime;

public interface TransferWordTemplateDTO {
    String getCode();
    Integer getQuantityReceived();
    String getSupplierName();
    String getCommodityNameL1();
    String getCommodityNameL2();
    LocalDateTime getSignDTG();
}
