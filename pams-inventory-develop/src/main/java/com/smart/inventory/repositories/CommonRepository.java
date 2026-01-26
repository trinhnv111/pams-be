package com.smart.inventory.repositories;

import org.springframework.data.domain.Page;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.inventory.dto.response.CommodityCategoryResponse;
import com.smart.inventory.dto.response.WarehouseResponse;

public interface CommonRepository {

    Page<WarehouseResponse> findAllPageWarehouse(BaseRequest request);

    Page<CommodityCategoryResponse> findAllPageCommodityCategory(BaseRequest request);
}


