package com.smart.warehouse_return.model.dto;

import com.smart.common.BaseEntity;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RrWarehouseDto {

    private Integer warehouseId;
    private String code;
    private String name;
    private Integer organizationId;
    private Integer parentId;
    private String location;
    private String warehouseType;
    private Integer warehouseManagerId;
    private Status status;
    private String gLCode;
}