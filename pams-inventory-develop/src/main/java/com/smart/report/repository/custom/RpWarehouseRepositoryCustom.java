package com.smart.report.repository.custom;

import org.springframework.data.domain.Page;
import com.smart.report.model.request.RpWarehouseSearchRequest;
import com.smart.report.model.response.RpWarehouseResponse;

public interface RpWarehouseRepositoryCustom {
    Page<RpWarehouseResponse> findAllWarehouse(RpWarehouseSearchRequest request);
}
