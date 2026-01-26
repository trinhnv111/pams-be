package com.smart.disposal_usage.controller;

import com.smart.constants.Role;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.dto.GoodsInventoryDTO;
import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.disposal_usage.service.InventoryService;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping(Role.V1_INVENTORY)
@RestController
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping("/get-page-inventory")
    @Operation(summary = "Lấy danh sách hàng hóa trong kho")
    public ResponseEntity<ResponseData<List<GoodsInventoryDTO>>> getPageInventory(
            @RequestParam Integer wareHouseID, /// HoanNNT - MBB - 23/04
            @RequestParam String name,
            @RequestParam String code,
            @RequestParam(defaultValue = "") List<String>  exceptionListCode
    ) {
        return ResponseUtils.success(inventoryService.getPageInventory(wareHouseID,name,code,exceptionListCode));
    }


    @GetMapping("/get-list-option-hhdvc2")
    public ResponseEntity<ResponseData<List<OptionSelectBox>>> getOptionHHDVC2ByType(@RequestParam String type,
                                                                                     @RequestParam String warehouseId) {
        return ResponseUtils.success(inventoryService.getOptionHHDVC2ByType(type, warehouseId));
    }



}
