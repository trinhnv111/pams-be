package com.smart.warehouse.services;

import org.springframework.data.domain.Page;
import com.smart.warehouse.model.request.CommodityTypeCategorySearchRequest;
import com.smart.warehouse.model.response.CommodityTypeCategoryResponse;

public interface CommodityTypeCategoryService {
    Page<CommodityTypeCategoryResponse> findAllCommodityTypeCategoryWithLevel3ByParentId(CommodityTypeCategorySearchRequest request);

    Page<CommodityTypeCategoryResponse> findAllCommodityTypeCategoryWithLevel2(CommodityTypeCategorySearchRequest request);
}



