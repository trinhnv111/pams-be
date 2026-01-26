package com.smart.warehouse.repository.custom;

import org.springframework.data.domain.Page;
import com.smart.warehouse.model.request.CommodityTypeCategorySearchRequest;
import com.smart.warehouse.model.response.CommodityTypeCategoryResponse;

public interface CommodityTypeCategoryRepositoryCustom {
    Page<CommodityTypeCategoryResponse> findAllCommodityTypeCategoryWithLevel3ByParentId(CommodityTypeCategorySearchRequest request);
    Page<CommodityTypeCategoryResponse> findAllCommodityTypeCategoryWithLevel2(CommodityTypeCategorySearchRequest request);
}


