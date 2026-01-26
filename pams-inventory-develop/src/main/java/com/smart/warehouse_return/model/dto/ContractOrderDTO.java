package com.smart.warehouse_return.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContractOrderDTO {
    private String contractNo;
    private Integer orderId;
    public ContractOrderDTO(String contractNo, Integer orderId) {
        this.contractNo = contractNo;
        this.orderId = orderId;
    }
}
