package com.smart.common.rest_client;

import com.smart.client.utils.ResponseData;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryAPI;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import com.smart.receipt.data.entity.inv.InvAssignment;
import com.smart.receipt.data.entity.inv.InvAssignmentProduct;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

@HttpExchange(url = "${custom.properties.url-base-pams-inventory-common}")
public interface PamsInventoryCommonClient {

    @GetExchange(url = "/v1.0/goods-receipt-note/{contractId}/get-assignment")
    ResponseData<List<InvAssignment>> getInvAssignment(
            @PathVariable Long contractId);

    @GetExchange(url = "/v1.0/goods-receipt-note/get-list-commodity")
    ResponseData<List<InvAssignmentProduct>> getListCommodity(
            @RequestParam(value = "search",defaultValue = "") String search, // Bỏ
            @RequestParam(value = "status",defaultValue = "") String status, // Bỏ
            @RequestParam(value = "isEnough",defaultValue = "") String isEnough, // Bỏ
            @RequestParam(value = "commodityType",defaultValue = "") String commodityType, // Bỏ
            @RequestParam("lstId") String lstId, //assignmentId
            @RequestParam("contractId") Integer contractId, //contractId
            @RequestParam("prototype") Integer prototype //product type
    );

    @GetExchange(url = "/v1.0/assignment/detail/{assignmentId}")
    ResponseData<InvAssignment> getInvAssignmentByAssignmentId(
            @PathVariable Long assignmentId);

    @PostExchange(value = "v1.0/CommodityTypeCategoryV2/get-commodity-type-category/2")
    ResponseData<List<CatCommodityTypeCategoryAPI>> getCommodityTypeCategoryV2(@RequestBody CatCommodityTypeCategorySearchRequest body);


    @GetExchange(url = "/v1.0/assignment/detail-none-permission/{assignmentId}")
    ResponseData<InvAssignment> getInvAssignmentNonePermissionByAssignmentId(
            @PathVariable Long assignmentId);
}
