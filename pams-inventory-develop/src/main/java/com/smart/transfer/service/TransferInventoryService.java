package com.smart.transfer.service;

import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.response.InventoryDto;

import java.util.List;

public interface TransferInventoryService {

    List<TransferInventory> getListInventoryByWarehouseId(Integer warehouseId,String tag);

    List<InventoryDto.InventoryResponseFinal> getListInventoryByWarehouseIdV2(Integer warehouseId, String tag,
                                                                              Integer isView, String transferBase);
}

