package com.smart.disposal_usage.model.dto;



import java.math.BigDecimal;

public interface IDisposalUsageDetails {

    Integer getOrderID();

    String getCode();

    Integer getInventoryId();

    Integer getWarehouseID();

    String getWarehouseName();

    String getWarehouseCode();

    Integer getCommodityTypeCategoryID();

    Integer getGoodsReceiptNoteDetailID();

    String getCommodityNameL2();

    String getCommodityCodeL2();

    String getTag();

    Integer getQuantity();

    Integer getExportquantity();

    Integer getDisposalQuantity();

    BigDecimal getUnitPrice();

    String getCardGroup();
    String getCardIssuer();

    String getParentName();

    BigDecimal getPublicationPrice();

    String getCostReceivingUnitCode();

    String getReceivingUnit();

    Integer getWithPublication();

    String getContent();

}
