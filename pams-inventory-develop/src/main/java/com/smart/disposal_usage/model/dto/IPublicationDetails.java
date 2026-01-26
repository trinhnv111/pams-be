package com.smart.disposal_usage.model.dto;

import java.math.BigDecimal;

public interface IPublicationDetails {
    Integer getPublicationDetailsID();

    String getCode();

    Long getWarehouseID();

    BigDecimal getUnitPrice();

    String getContractNo();

    Integer getInventoryId();

    String getParentCommodityCodeL2();

    String getCommodityCodeL2();

    String getReceivingUnit();

    String getCostReceivingUnitCode();

    String getParentCommodityNameL2();

    Integer getTotalPublications();

    Integer getOthers();

    Integer getDesignChanges();

    Integer getDamagedDuringPackaging();

    Integer getQuantityUsed();

    Integer getQuantity();

    Integer getExportQuantity();

    String getCommodityNameL2();

    String getDisposalType();

    String getWarehouseName();

    String getWarehouseCode();
}
