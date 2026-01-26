package com.smart.report.model.response;

public interface IReportWorkpieceResponse {
    String getWarehouseCode();

    String getWarehouseName();

    String getManagerId();

    Double getSumQuantity();

    Double getTotalValue();

    Double getAvgUnitPricePerQuantity();
}
