package com.smart.warehouse_return.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommodityInfoDTO {
    private String code;
    private String name;
    private String nameCardPortal;

    public CommodityInfoDTO(String code, String name, String nameCardPortal) {
        this.code = code;
        this.name = name;
        this.nameCardPortal = nameCardPortal;

    }
}
