package com.smart.inventory.repositories.custom.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.inventory.dto.response.CommodityCategoryResponse;
import com.smart.inventory.dto.response.WarehouseResponse;
import com.smart.inventory.repositories.CommonRepository;

import java.util.HashMap;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class CommonRepositoryImpl extends CardSchemaBaseRepository implements CommonRepository {

    @Override
    public Page<WarehouseResponse> findAllPageWarehouse(BaseRequest request) {
        Map<String, Object> params = new HashMap<>();
        String sql = """
                SELECT wW.WarehouseID as warehouseId,\s
                       wW.Code as warehouseCode,\s
                       wW.Name as warehouseName
                FROM card.wh_Warehouse wW
                WHERE (1 = 1) AND wW.Status = 21 AND wW.deleted = 0  and wW.Approval_status  = 1 
                """;
        if (request.getSearch() != null) {
            sql += " AND (wW.Name LIKE :search OR wW.Code LIKE :search)";
            params.put("search", appendLikeExpression(request.getSearch()));
        }

        return getListPagination(sql, params, request, WarehouseResponse.class);
    }

    @Override
    public Page<CommodityCategoryResponse> findAllPageCommodityCategory(BaseRequest request) {
        Map<String, Object> params = new HashMap<>();
        String sql = """
                SELECT wCTC.CommodityTypeCategoryID as commodityCategoryId,\s
                       wCTC.Code commodityCategoryCode,\s
                       wCTC.Name commodityCategoryName,\s
                       wCTC.Level
                FROM card.wh_CommodityTypeCategory wCTC
                WHERE (1 = 1)
                  AND wCTC.Level = 3 AND wCTC.Status = 21 and wCTC.Approval_status  = 1 AND wCTC.deleted = 0 
                """;
        if (request.getSearch() != null) {
            sql += " AND (wCTC.Name LIKE :search OR wCTC.Code LIKE :search)";
            params.put("search", appendLikeExpression(request.getSearch()));
        }
        return getListPagination(sql, params, request, CommodityCategoryResponse.class);
    }
}
