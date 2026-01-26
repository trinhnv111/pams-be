package com.smart.inventory.dto.request;

import lombok.Data;

@Data
public class ExportInventoryFileRequest {

    private Integer warehouseId;
    private Integer organizationId;
    private Integer productId;
    private String productName;

}
