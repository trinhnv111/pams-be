package com.smart.disposal_usage.model.dto;

import java.math.BigDecimal;

public interface IInventory {

    Integer getInventoryId();

    Integer getWareHouseID();

    Integer getCommodityTypeCategoryID();

    Integer getGoodsReceiptNoteDetailID();

    String getCommodityNameL2();

    String getCommodityCodeL2();

    Integer getQuantity();
    Integer getExportquantity();

    BigDecimal getUnitPrice();
    BigDecimal getPublicationPrice();
    String getCardGroup();
    String getCardIssuer();

    String getParentName();

}
