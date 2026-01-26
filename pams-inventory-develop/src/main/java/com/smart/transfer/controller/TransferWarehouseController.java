package com.smart.transfer.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.transfer.entity.TransferWarehouse;
import com.smart.transfer.service.TransferWarehouseService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/warehouse")
public class TransferWarehouseController {

    private final TransferWarehouseService transferWarehouseService;

    @GetMapping("/search")
    public ResponseEntity<ResponseData<List<TransferWarehouse>>> getListWarehouse() {
        return ResponseUtils.success(transferWarehouseService.getListWarehouse());
    }

}
