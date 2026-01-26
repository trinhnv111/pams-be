package com.smart.warehouse.repository.custom.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.warehouse.model.request.CommodityTypeCategorySearchRequest;
import com.smart.warehouse.model.response.CommodityTypeCategoryResponse;
import com.smart.warehouse.repository.custom.CommodityTypeCategoryRepositoryCustom;

import java.util.HashMap;
import java.util.Map;
@Repository
@RequiredArgsConstructor
@Slf4j
public class CommodityTypeCategoryRepositoryCustomImpl extends CardSchemaBaseRepository implements CommodityTypeCategoryRepositoryCustom {

    @Override
    public Page<CommodityTypeCategoryResponse> findAllCommodityTypeCategoryWithLevel3ByParentId(CommodityTypeCategorySearchRequest request){
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        // Log request
        log.info("Search request - GoodsReceiptNoteId: {}, SearchText: {}",
                request.getCommodityTypeCategoryId(), request.getSearchText());
        query.append("Select CommodityTypeCategoryID as commodityTypeCategoryId, ")
                .append("ParentID as parentId, ")
                .append("Code as code, ")
                .append("Name as name ")
                .append("from card.wh_CommodityTypeCategory where  Deleted = 0 and Status = 21 and Level = 3");
        if(request.getParentId() !=null){
            query.append(" AND ParentID = :parentId");
            params.put("parentId", request.getParentId());
        }
        if(request.getCommodityTypeCategoryId() !=null){
            query.append(" AND CommodityTypeCategoryID = :commodityTypeCategoryId");
            params.put("commodityTypeCategoryId", request.getCommodityTypeCategoryId());
        }
        if (StringUtils.isNotBlank(request.getSearchText())) {
            query.append(" AND (Code Like :searchText ")
                    .append(" OR Name like :searchText )");
            params.put("searchText", appendLikeExpression(request.getSearchText()));
        }
        query.append(" GROUP BY ")
                .append(" CommodityTypeCategoryID , ParentID, Code, Name");
        return getListPagination(query.toString(), params, request, CommodityTypeCategoryResponse.class, "Code");
    }
    @Override
    public Page<CommodityTypeCategoryResponse> findAllCommodityTypeCategoryWithLevel2(CommodityTypeCategorySearchRequest request){
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        // Log request
        log.info("Search request - GoodsReceiptNoteId: {}, SearchText: {}",
                request.getCommodityTypeCategoryId(), request.getSearchText());
        query.append("Select CommodityTypeCategoryID as commodityTypeCategoryId, ")
                .append("ParentID as parentId, ")
                .append("Code as code, ")
                .append("Name as name ")
                .append("from card.wh_CommodityTypeCategory where Level = 2 and Deleted = 0 and Status = 21");
        if(request.getCommodityTypeCategoryId() !=null){
            query.append(" AND CommodityTypeCategoryID = :commodityTypeCategoryId");
            params.put("commodityTypeCategoryId", request.getCommodityTypeCategoryId());
        }
        if (StringUtils.isNotBlank(request.getSearchText())) {
            query.append(" AND (Code Like :searchText ")
                    .append(" OR Name like :searchText )");
            params.put("searchText", appendLikeExpression(request.getSearchText()));
        }
        query.append(" GROUP BY ")
                .append(" CommodityTypeCategoryID , ParentID, Code, Name");
        return getListPagination(query.toString(), params, request, CommodityTypeCategoryResponse.class, "Code");
    }
}


