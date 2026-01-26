package com.smart.manage_warehouse.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.manage_warehouse.model.dto.CatInventoryDTO;

public interface CatInventoryService {
    Page<CatInventoryDTO> getInventoriesByWarehouseName(String warehouseName, Pageable pageable);
    Page<CatInventoryDTO> getInventoriesByWarehouseID(Integer warehouseId, Pageable pageable);
    Page<CatInventoryDTO> searchInventory(Integer warehouseId, String keyword, Pageable pageable);

    Page<CatInventoryDTO> searchInventoryDetailImport(Integer warehouseId, String commodityCodeL2, String keyword, Pageable pageable);

}