package com.smart.disposal_usage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferExportUsingDto {
    private int warehouseId;
    private String warehouseName;
    private List<InventoryDto> listInventory;

}
