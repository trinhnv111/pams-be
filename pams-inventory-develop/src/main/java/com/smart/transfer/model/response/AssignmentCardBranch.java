package com.smart.transfer.model.response;

import java.math.BigDecimal;

public interface AssignmentCardBranch {
    String getWarehouseId();
    String getWarehouseName();
    String getNameL1();
    String getCardGroup();
    String getNameL2();
    String getUnit();
    Long getDcQuantityTransfer();
    BigDecimal getUnitPrice();
    BigDecimal getTotalAmount();

    Integer getDcTransferDetailsID();
    String getInventoryIDStr();

}

