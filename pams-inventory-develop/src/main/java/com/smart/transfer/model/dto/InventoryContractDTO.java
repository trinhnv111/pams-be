package com.smart.transfer.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface InventoryContractDTO{
    String getContractNo();
    BigDecimal getUnitPrice();
    Integer getQuantity();
    LocalDateTime getReceiptDate();
    String getAssignmentCode();
    Integer getInventoryId();
    Integer getTransferQuantity();
}
