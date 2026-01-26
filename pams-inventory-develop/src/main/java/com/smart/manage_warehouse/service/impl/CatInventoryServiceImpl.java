package com.smart.manage_warehouse.service.impl;

import com.smart.disposal_usage.model.constant.GlobalConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatInventoryDTO;
import com.smart.manage_warehouse.repository.CatInventoryRepository;
import com.smart.manage_warehouse.repository.CatWarehouseRepository;
import com.smart.manage_warehouse.service.CatInventoryService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Service
@RequiredArgsConstructor
@Slf4j
public class CatInventoryServiceImpl implements CatInventoryService {
    private final CatWarehouseRepository catWarehouseRepository;
    private final CatInventoryRepository catInventoryRepository;

    @Override
    public Page<CatInventoryDTO> getInventoriesByWarehouseName(String warehouseName, Pageable pageable) {
        CatWarehouse warehouse = catWarehouseRepository.findByWarehouseName(warehouseName.trim());
        if (warehouse == null) {
            throw new RuntimeException("Không tìm thấy kho với tên: " + warehouseName);
        }

        return catInventoryRepository.findByWarehouseId(warehouse.getWarehouseId(), pageable);
    }

    @Override
    public Page<CatInventoryDTO> getInventoriesByWarehouseID(Integer warehouseId, Pageable pageable) {
        CatWarehouse warehouse = catWarehouseRepository.findByWarehouseId(warehouseId);
        if (warehouse == null) {
            throw new RuntimeException("Không tìm thấy kho với warehouseID "+ warehouseId);
        }
        return catInventoryRepository.findByWarehouseId(warehouse.getWarehouseId(), pageable);
    }

    @Override
    public Page<CatInventoryDTO> searchInventory(Integer warehouseId, String keyword, Pageable pageable) {
        if (warehouseId == null) {
            throw new IllegalArgumentException("Warehouse ID cannot be null");
        }

        if (keyword == null) {
            keyword = "";
        }

        return catInventoryRepository.searchByWarehouseNameAndKeyword(warehouseId, keyword, pageable);
    }

    @Override
    public Page<CatInventoryDTO> searchInventoryDetailImport(Integer warehouseId, String commodityCodeL2, String keyword, Pageable pageable) {
        if (warehouseId == null) {
            throw new IllegalArgumentException("Warehouse ID cannot be null");
        }

        if (keyword == null || keyword.trim().isEmpty()) {
            keyword = "";
        }

        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try {
            // Thử parse keyword thành ngày
            LocalDate date = LocalDate.parse(keyword.trim(), inputFormatter);
            LocalDateTime startDate = date.atStartOfDay();  // 00:00:00 ngày đó
            LocalDateTime endDate = date.plusDays(1).atStartOfDay(); // 00:00:00 ngày kế tiếp

            // Gọi query tìm theo khoảng ngày
            return catInventoryRepository.searchByDate(warehouseId, commodityCodeL2, startDate, endDate,
                    GlobalConstant.NHAP_KHO_PREFIX, pageable);

        } catch (DateTimeParseException e) {
            // Không phải ngày -> fallback search theo keyword như cũ
            return catInventoryRepository.searchByWarehouseNameAndCommodityCodeL2(warehouseId, commodityCodeL2, keyword,
                    GlobalConstant.NHAP_KHO_PREFIX, pageable);
        }
    }


}
