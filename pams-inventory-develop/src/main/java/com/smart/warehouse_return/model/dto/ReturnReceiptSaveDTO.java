package com.smart.warehouse_return.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReturnReceiptSaveDTO {
    private List<WarehouseSaveDTO> warehouseSaveList;
    private List<CommonSaveDTO> commonSaveList;
}
