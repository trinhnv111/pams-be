package com.smart.warehouse_return.repository.custom.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import com.smart.constants.Constant;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.common.utils.StringUtil;
import com.smart.warehouse_return.model.dto.ReturnReceiptDto;
import com.smart.warehouse_return.model.request.ReturnReceiptRequest;
import com.smart.warehouse_return.repository.custom.RrReturnReceiptRepositoryCustom;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Repository
public class RrReturnReceiptRepositoryCustomImpl  extends CardSchemaBaseRepository implements RrReturnReceiptRepositoryCustom {

    /**
     * Tìm kiếm và tìm kiếm nâng cao trả theo page
     * @param request
     * @return
     */
    @Override
    public Page<ReturnReceiptDto> search(ReturnReceiptRequest request) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();
        if(Objects.isNull(request.getPage())) {
            request.setPage(0);
        } else {
            request.setPage(request.getPage() - 1);
        }
        //Build select
        buildSearchBase(query, params, request);
        return getListPagination(query.toString(), params, request, ReturnReceiptDto.class,"CreatedDTG DESC");
    }

    /**
     * Tìm kiếm và tìm kiếm nâng cao trả toàn bộ dữ liệu
     * @param request
     * @return
     */
    @Override
    public List<ReturnReceiptDto> searchAll(ReturnReceiptRequest request) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();
        //Build select
        buildSearchBase(query, params, request);
        return getList(query.toString(), params, ReturnReceiptDto.class);
    }


    /**
     * Build String Select cơ bản
     * @param query
     */
    //huydq - SSV - 22/04 - begin
    private void buildSearchBase(StringBuilder query, Map<String, Object> params, ReturnReceiptRequest request) {
        query.append("select r.ReturnReceiptID,\n" +
                "       r.Code as code,\n" +
                "       w.Name as warehouseName,\n" +
                "       r.WarehouseID as warehouseId,\n" +
                "       c.CommonName as returnBase,\n" +
                "       r.CreatedDTG as createdDtg,\n" +
                "       r.CreatedFullName as createdFullName,\n" +
                "       r.Status as status,\n" +
                "       r.Deleted as deleted,\n" +
                "       c1.CommonName as typeID\n" +
                "from card.wh_ReturnReceipt r");
        query.append(" left join card.wh_Warehouse w on r.WarehouseID = w.WarehouseID and w.Deleted = 0");
        query.append(" left join card.wh_Common_Card c on r.ReturnBase = c.CommonCode");
        query.append(" left join card.wh_Common_Card c1 on r.TypeID = c1.CommonCode");
        query.append(" where r.Deleted = 0 and r.SaveDraft = 0"); //MBBBB

        if (!StringUtil.isEmpty(request.getSearch())) {
//            query.append(" and (r.CreatedFullName like :searchText");
            query.append(" and r.Code like :searchText");
//            query.append(" or w.Name like :searchText");
//            query.append(" or c.CommonCode like :searchText)");
            params.put("searchText", appendLikeExpression(request.getSearch()));
        }

        if(request.getStatus() != Constant.NUMBER_ZERO ) {
            query.append(" and r.Status = :status");
            params.put("status", request.getStatus());
        }

        if (!StringUtil.isEmpty(request.getFromCreatedDtg())) {
            query.append(" and r.CreatedDTG >= :fromDate");
            params.put("fromDate", request.getFromCreatedDtg() + " 00:00:00");
        }

        if (!StringUtil.isEmpty(request.getToCreatedDtg())) {
            query.append(" and r.CreatedDTG <= :toDate");
            params.put("toDate", request.getToCreatedDtg() + " 23:59:59");
        }

        if(!StringUtil.isEmpty(request.getCode())) {
            query.append(" and r.Code like :code");
            params.put("code", appendLikeExpression(request.getCode()));
        }

        log.info("FromDate from request: {}", request.getCreatedDtg());
    }
    //huydq - SSV - 22/04 - end
}

