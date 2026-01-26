package com.smart.warehouse_return.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReturnReceiptDto {
    private Integer ReturnReceiptID;
    private String code;
    private String warehouseName;
    private String warehouseId;
    private String returnBase;
    private String createdDtg;
    private String createdBy;
    private String createdFullName;
    private Integer status;
    private String statusName;
    private Integer deleted;
    private String typeID;

}
