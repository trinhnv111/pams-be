package com.smart.report.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommodityTypeCategoryInWarehouse{
    private Integer warehouseId;
    private Collection<Integer> commodityTypeCategoryIds;
}
