package com.smart.report.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportCommonResponse {
    List<CommodityTypeResponse> commodityTypes;
    List<WarehouseResponse> warehouses;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class CommodityTypeResponse {
        Integer commodityTypeCategoryId;
        String commodityTypeName;
        String commodityTypeCode;
        Integer commodityTypeLevel;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class WarehouseResponse {
        Integer warehouseId;
        String warehouseName;
        String warehouseCode;
    }
}
