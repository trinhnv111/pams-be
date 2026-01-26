package com.smart.warehouse.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.smart.constants.Role;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.warehouse.model.request.CommodityTypeCategorySearchRequest;
import com.smart.warehouse.model.response.CommodityTypeCategoryResponse;
import com.smart.warehouse.services.CommodityTypeCategoryService;

@RestController
@RequestMapping(Role.V1_COMMODITY_TYPE_CATEGORY)
@RequiredArgsConstructor
public class CommodityTypeCategoryController {
    private final CommodityTypeCategoryService commodityTypeCategoryService;
    @PostMapping("/find-all-commodity-type-category-with-level-2")
    @Operation(summary = "Tìm kiếm danh sách hàng hóa vật tư")
    public ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> findAllCommodityTypeCategoryWithLevel2(
            @RequestBody CommodityTypeCategorySearchRequest request) {
        return ResponseUtils.success(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(request));
    }
    @PostMapping("/find-all-commodity-type-category-with-level-3")
    @Operation(summary = "Tìm kiếm danh sách hàng hóa vật tư")
    public ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> findAllCommodityTypeCategoryWithLevel3ByParentId(
            @RequestBody CommodityTypeCategorySearchRequest request) {
        return ResponseUtils.success(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(request));
    }
}


