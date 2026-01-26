package com.smart.report.model.response;

import java.math.BigDecimal;

public interface IExportReportDay2 {
     String getCostReceivingUnitCode();
     String getDate();
     BigDecimal getSumTotalAmount();
     String getFeecode();
     String getDescription();
     String getGlCode();
     String getWarehouseCode();
     String getWarehouseName();
}
