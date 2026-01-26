package com.smart.report.model.response;

import lombok.Data;


@Data
public class IReportInventoryInOutStock {
    private String cardGroup;
    private String cardIssuer;
    private String commodityCodeL2;
    private String commodityNameL2;
    private String nameCardPortal;
    private Integer parentID;
    private String commodityCodeL1;
    private String commodityNameL1;
    private String unit;
    private Integer warehouseID;
    private String warehouseName;
}

