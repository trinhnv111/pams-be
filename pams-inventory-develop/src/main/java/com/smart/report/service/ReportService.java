package com.smart.report.service;

import com.smart.report.model.request.*;
import org.springframework.data.domain.Page;
import com.smart.report.model.response.ReportCommonResponse;
import com.smart.report.model.response.RpInventoryResponse;
import com.smart.report.model.response.RpWarehouseResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface ReportService {

    byte[] reportReturn(ReportRequest request) throws IOException;

    ReportCommonResponse findReportCommonItem();

    byte[] inventoryReport(ReportRequest request) throws IOException;

    byte[] warehouseInventoryReport(ReportRequest request) throws IOException;

    byte[] warehouseReceiveReport(ReportRequest request) throws IOException;

    byte[] materialExportReport(ReportRequest request) throws IOException;

    byte[] HOReport(ReportRequest request) throws IOException;

    List<Map<String, Object>> exportReportDay(String startTime, String endTime, List<Long> listWarehouseId) throws IOException;

    byte[] exportReportMonth(List<Long> warehouseId, String month) throws IOException;

    byte[] exportReportMonth1(ExportReportMonthRequest request) throws IOException;

    Page<RpWarehouseResponse> findAllWarehouse(RpWarehouseSearchRequest request);

    Page<RpInventoryResponse> findAllInventoryInWarehouse(RpInventorySearchRequest request);

    byte[] exportReportInventoryAccounting(InventoryAccountingRequest request) throws IOException;

    byte[] exportInventoryPrint(List<Long> warehouseIds, String dateTo) throws IOException;

    byte[] inventoryWorkpieceReport(ReportRequest request) throws IOException;

    byte[] exportCardErrorPrint(List<Long> warehouseId, String startDate, String endDate) throws IOException;

    byte[] exportReportYear(List<Long> warehouseId, String startDate, String endDate,
                            String cardGroup, String commodityCodeL2) throws IOException;

    byte[] exportInventoryInOutStock(ExportInventoryInOutStockRequest request) throws IOException;

}
