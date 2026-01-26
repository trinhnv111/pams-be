package com.smart.transfer.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NccResponse {
    private String supplierName;
    private Integer quantity;
    private Integer inventoryId;
}
