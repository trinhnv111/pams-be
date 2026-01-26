package com.smart.report.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryAccountingRequest {
    private List<CommodityTypeCategoryInWarehouse> commodityTypeCategoryInWarehouse;
    private LocalDate endDate;
}
