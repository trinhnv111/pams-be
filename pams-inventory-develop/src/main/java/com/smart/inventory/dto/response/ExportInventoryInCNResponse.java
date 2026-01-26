package com.smart.inventory.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ExportInventoryInCNResponse {

    // TenChiNhanh
    private String organizationName;
    // DateNow+1
    private String dateNowPlus1;
    // DateNow
    private String dateNow;
    // List[ comodityCodeL2, commodityNameL2, quantity ]
    List<ExportWarehouseInventoryResponse> responses;

}

