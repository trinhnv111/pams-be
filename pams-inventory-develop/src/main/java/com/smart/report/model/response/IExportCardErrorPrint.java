package com.smart.report.model.response;

public interface IExportCardErrorPrint {
    String getWarehouseCode();

    String getWarehouseName();

    String getCommodityCodeL2();

    String getCommodityNameL2();

    Integer getDefectiveMaterial();

    Integer getDamagedPrint();

    Integer getTestLiveUatMaterial();

    Integer getDamagedDuringPackaging();

    Integer getDesignChanges();

    Integer getOthers();

    Integer getTotal();
    Integer getParentID();
}
