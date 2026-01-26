package com.smart.disposal_usage.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DtoCustom {
    private Integer warehouseID;
    private BigDecimal personalizationStella;
    private BigDecimal personalizationNoStella;

    // HoanNNT - MBB - 20/05 - Lấy ID những lệnh điều chuyển đang được sử dụng
    private String dcTransferOrderID;
    private String disposalUsageOrdersCode;

    // Lấy Inventoty ID + SL còn lại theo inventoryID
    private Integer inventoryID;
    private Integer remainQuantity;

    private String tag;

}
