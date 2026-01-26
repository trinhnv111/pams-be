package com.smart.transfer.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.transfer.entity.TransferWarehouse;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvWarehouseDTO {
    private Integer id;
    private String name;

    public InvWarehouseDTO(TransferWarehouse input) {
        this.id = input.getWarehouseId();
        this.name = input.getName();
    }
}
