package com.smart.warehouse_return.repository.custom.impl;

import com.alibaba.excel.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.warehouse_return.model.dto.ReturnReceiptDetailDto;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
import com.smart.warehouse_return.repository.custom.RrReturnReceiptDetailRepositoryCustom;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Repository
@RequiredArgsConstructor
public class RrReturnReceiptDetailRepositoryCustomImpl  extends CardSchemaBaseRepository implements RrReturnReceiptDetailRepositoryCustom {
    @Override
    public Page<ReturnReceiptDetailDto> search(ReturnReceiptDetailSearchRequest request) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        query.append(" SELECT ")
                .append(" rd.ReturnReceiptDetailID as id, ")
                .append(" rd.TagReturn as tagReturn, ")
                .append(" ctc.BreadCrumbCode as breadCrumbCode, ")
                .append(" ctc.Name as name, ")
                .append(" rd.Code as code, ")
                .append(" a.ContractNo as contractNo, ")
                .append(" a.AssignmentCode as assignmentCode, ")
                .append(" rd.Price as price, ")
                .append(" rd.QuantityReturn as quantityReturn, ")
                .append(" rd.Quantity as quantity, ")
                .append(" rd.Status as status ")
                .append(" FROM card.wh_ReturnReceiptDetail rd ")
                .append(" LEFT JOIN card.wh_CommodityTypeCategory ctc ")
                .append(" ON ctc.CommodityTypeCategoryID = rd.CommodityTypeCategoryID ")
                .append(" LEFT JOIN card.wh_Assignment a ")
                .append(" ON a.AssignmentCode = rd.AssignmentCode ")
                .append(" WHERE 1=1 and rd.deleted = 0 ");

        if (request.getReturnReceiptId() != null) {
            query.append(" AND rd.ReturnReceiptID = :returnReceiptId ");
            params.put("returnReceiptId", request.getReturnReceiptId());
        }

        if (StringUtils.isNotBlank(request.getSearchText())) {
            query.append(" AND ( ctc.BreadCrumbCode LIKE :searchText ")
                    .append(" OR ctc.Name LIKE :searchText ")
                    .append(" OR rd.Code LIKE :searchText ")
                    .append(" OR a.ContractNo LIKE :searchText ")
                    .append(" OR a.AssignmentCode LIKE :searchText ) ");
            params.put("searchText", appendLikeExpression(request.getSearchText()));
        }

        log.info("Search query: {}", query);
        log.info("Parameters: {}", params);

        return getListPagination(query.toString(), params, request, ReturnReceiptDetailDto.class, "id DESC");
    }

}
