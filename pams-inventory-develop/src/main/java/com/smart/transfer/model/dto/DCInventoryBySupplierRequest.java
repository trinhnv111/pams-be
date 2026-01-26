package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DCInventoryBySupplierRequest {
    private Integer warehouseId;
    private List<Integer> supplierID;
    private String transferBase;
}
