package com.smart.transfer.service.impl;

import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.transfer.model.dto.TransferInventoryDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.response.InventoryDto;
import com.smart.transfer.repository.TransferInventoryRepository;
import com.smart.transfer.service.TransferInventoryService;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class TransferInventoryServiceImpl implements TransferInventoryService {

    private final TransferInventoryRepository transferInventoryRepository;

    @Override
    public List<TransferInventory> getListInventoryByWarehouseId(Integer warehouseId,String tag) {
        return transferInventoryRepository.getListInventory(warehouseId, tag);
    }

    @Override
    public List<InventoryDto.InventoryResponseFinal> getListInventoryByWarehouseIdV2(Integer warehouseId, String tag,
                                                                                     Integer isView, String transferBase) {
        List<InventoryDto.InventoryResponse> inventoryResponse = new ArrayList<>();
        if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
            inventoryResponse = transferInventoryRepository.getListInventoryV2WithTransferBaseError(warehouseId, tag, isView);
        } else {
            inventoryResponse = transferInventoryRepository.getListInventoryV2(warehouseId, tag, isView);
        }
        List<InventoryDto.InventoryResponseFinal> res = new ArrayList<>();
        inventoryResponse.forEach(t -> {
            InventoryDto.InventoryResponseFinal item = new InventoryDto.InventoryResponseFinal();
            TransferInventory inventory = t.getTransferInventory();
            BeanUtils.copyProperties(inventory, item);
            item.setSupplierName(t.getSupplierName());
            item.setSupplierID(t.getSupplierID());
            res.add(item);
        });

        return res;

    }
}
