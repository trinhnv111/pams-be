package com.smart.transfer.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.response.InventoryDto;
import com.smart.transfer.service.TransferInventoryService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/inventory")
public class TransferInventoryController {

    private final TransferInventoryService transferInventoryService;

    @GetMapping("/search")
    public ResponseEntity<ResponseData<List<TransferInventory>>> getListGoodsByWarehouseId(
            @RequestParam Integer warehouseId,
            @RequestParam(defaultValue = "") String tag) {
        return ResponseUtils.success(transferInventoryService.getListInventoryByWarehouseId(warehouseId,tag));
    }

    @GetMapping("/searchV2")
    public ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> getListGoodsByWarehouseIdV2(
            @RequestParam Integer warehouseId,
            @RequestParam(defaultValue = "") String tag,
            @RequestParam(defaultValue = "0") Integer isView,
            @RequestParam String transferBase
    ) {
        return ResponseUtils.success(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId,tag,isView, transferBase));
    }

}

