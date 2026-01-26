package com.smart.inventory.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ConditionExportInventory {

    private List<Integer> warehouseId;
    private List<Integer> orgId;
    private List<String> commodityCode;

    private Integer type;

}



