package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.transfer.entity.TransferCommodityTypeCategory;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommodityTypeDTO {
    private Integer id;
    private String breadCrumbCode;
    private String name;
    private String quantity;
    private boolean checked;

    public CommodityTypeDTO(TransferCommodityTypeCategory input) {
        this.id = input.getCommodityTypeCategoryId();
        this.breadCrumbCode = input.getBreadCrumbCode();
        this.name = input.getName();
    }

    public CommodityTypeDTO(TransferCommodityTypeCategory input, Integer quantity) {
        this.id = input.getCommodityTypeCategoryId();
        this.breadCrumbCode = input.getBreadCrumbCode();
        this.name = input.getName();
        this.quantity = String.valueOf(quantity);
    }
}
