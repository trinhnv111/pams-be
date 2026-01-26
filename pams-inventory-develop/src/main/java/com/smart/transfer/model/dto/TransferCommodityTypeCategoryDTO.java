package com.smart.transfer.model.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TransferCommodityTypeCategoryDTO {
    private Long commodityTypeCategoryId;
    private String name;
    private String code;
    private String nameCardPortal;
    private Integer deleted;
    private TransferCommodityTypeCategoryDTO parent;

    public TransferCommodityTypeCategoryDTO(Long commodityTypeCategoryId, String name, String code,String nameCardPortal,
                                            Integer deleted, TransferCommodityTypeCategoryDTO parent) {
        this.commodityTypeCategoryId = commodityTypeCategoryId;
        this.name = name;
        this.code = code;
        this.nameCardPortal = nameCardPortal;
        this.deleted = deleted;
        this.parent = parent;
    }

    // Getters and setters
}
