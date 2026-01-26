package com.smart.transfer.model.dto;

public interface CommodityConfigDetailDTO{
    Long getMainCommodityId();
    Long getCommodityTypeCategoryId();
    String getName();
    String getCode();
    String getBreadCrumbCode();
    Integer getInventoryQuantity();
}
