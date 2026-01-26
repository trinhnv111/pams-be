package com.smart.disposal_usage.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.dto.CommonDto;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.disposal_usage.service.DisposalCommodityTypeCategoryService;
import com.smart.disposal_usage.service.DisposalCommonService;

import java.math.BigDecimal;
import java.util.List;

@RequestMapping("/v1.0/common")
@RestController
@RequiredArgsConstructor
public class DisposalCommonController {

    private final DisposalCommonService disposalCommonService;
    private final DisposalCommodityTypeCategoryService disposalCommodityTypeCategoryService;

    @GetMapping("/get-list-option")
    public ResponseEntity<ResponseData<List<OptionSelectBox>>> getOptionDisposalUsageOrders (
            @RequestParam String optionType) {
        return ResponseUtils.success(disposalCommonService.toListOptionCommonByCommonType(optionType));
    }


    @GetMapping("/get-list-common")
    public ResponseEntity<ResponseData<List<CommonDto>>> getCommonByType (
            @RequestParam String optionType) {
        return ResponseUtils.success(disposalCommonService.getOptionSelectCommon(optionType));
    }

    @GetMapping("/get-list-commodity-type-category")
    public ResponseEntity<ResponseData<List<DisposalCommodityTypeCategory>>> getListCommodityTypeCategory () {
        return ResponseUtils.success(disposalCommodityTypeCategoryService.getListCommodityTypeCategory());
    }

    /// HoanNNT - SSV - 15/05 - lấy chi phái cá thể hóa
    @GetMapping("/get-personalization-price")
    public ResponseEntity<ResponseData<BigDecimal>> getPersonalizationPrice(
            @RequestParam Long wareHouseID, @RequestParam String commonNameL2) {
        return ResponseUtils.success(disposalCommonService.getPersonalizationPrice(wareHouseID, commonNameL2));
    }

}
