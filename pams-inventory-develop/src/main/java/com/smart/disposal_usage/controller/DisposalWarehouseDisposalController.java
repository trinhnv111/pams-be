package com.smart.disposal_usage.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.disposal_usage.service.DisposalWarehouseService;
import com.smart.warehouse.model.dto.WarehouseDTO;

import java.util.List;

@RequestMapping("/v1.0/disposal-usage-order/warehouse")
@RestController
@RequiredArgsConstructor
public class DisposalWarehouseDisposalController {

    private final DisposalWarehouseService disposalWarehouseService;

    @GetMapping("/get-list-option")
    public ResponseEntity<ResponseData<List<WarehouseDTO>>> getOptionDisposalUsageOrders() {
        return ResponseUtils.success(disposalWarehouseService.getAllWareHouse());
    }

    @GetMapping("/get-list-option-gl")
    public ResponseEntity<ResponseData<List<OptionSelectBox>>> getOptionGL() {
        return ResponseUtils.success(disposalWarehouseService.getAllListOprionSelectBoxGL());
    }

    @GetMapping("/get-list-option-hhdvc2")
    public ResponseEntity<ResponseData<List<OptionSelectBox>>> getOptionHHDVC2ByTypeNotLike(@RequestParam String type) {
        return ResponseUtils.success(disposalWarehouseService.getOptionHHDVC2ByTypeNotLike(type));
    }


}
