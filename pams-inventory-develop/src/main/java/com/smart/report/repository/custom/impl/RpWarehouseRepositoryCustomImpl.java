package com.smart.report.repository.custom.impl;

import com.alibaba.excel.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.report.model.request.RpWarehouseSearchRequest;
import com.smart.report.model.response.RpWarehouseResponse;
import com.smart.report.repository.custom.RpWarehouseRepositoryCustom;

import java.util.HashMap;
import java.util.Map;

@Repository
@RequiredArgsConstructor
@Slf4j
public class RpWarehouseRepositoryCustomImpl extends CardSchemaBaseRepository implements RpWarehouseRepositoryCustom {
    @Override
    public Page<RpWarehouseResponse> findAllWarehouse(RpWarehouseSearchRequest request){
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();
        log.info("findAllWarehouse, SearchText: {}",request.getName());
        query.append("select distinct w.WarehouseID, w.Name")
                .append(" from card.wh_Inventory i join card.wh_Warehouse w on i.wareHouseID = w.WarehouseID ")
                .append(" where i.Deleted = 0 and w.Deleted = 0 ");
        if(StringUtils.isNotBlank(request.getName())){
            query.append("and w.Name LIKE :name");
            params.put("name", appendLikeExpression(request.getName()));
        }
        return getListPagination(query.toString(), params, request, RpWarehouseResponse.class, "name");

    }
}
