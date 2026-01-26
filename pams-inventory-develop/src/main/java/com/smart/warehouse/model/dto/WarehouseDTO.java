package com.smart.warehouse.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.BaseDTO;
import com.smart.common.enums.Status;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseDTO extends BaseDTO implements Serializable {
    Integer warehouseId;
    String code;
    String name;
    Integer organizationId;
    Integer parentId;
    String location;
    String warehouseType;
    Integer warehouseManagerId;
    Status status;
    String gLCode;
}

