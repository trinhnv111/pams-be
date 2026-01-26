package com.smart.transfer.model.response;

public interface ITransferReportResponse {
    String getOrderCode();

    String getTransferTypeName();

    String getGlCode();

    Integer getWarehouseId();

    String getWarehouseName();

    Integer getQuantityActive();

    Integer getQuantityVisa();

    Integer getQuantityJcb();

    Integer getQuantityMerchandise();

    Integer getQuantityCleaningAlcohol();

    Integer getQuantityVisaHi();

    String getFromDate(); // Ngày bắt đầu

    String getToDate();   // Ngày kết thúc
}
