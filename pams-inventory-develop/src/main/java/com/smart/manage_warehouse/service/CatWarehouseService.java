package com.smart.manage_warehouse.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatWarehouseDTO;
import com.smart.manage_warehouse.model.request.WarehouseSearchRequest;

import java.util.List;

public interface CatWarehouseService {

    Page<CatWarehouseDTO> search(WarehouseSearchRequest request, Pageable pageable);

    List<CatWarehouseDTO> findGeneralInfo();

    byte[] exportExcel(WarehouseSearchRequest request);

    CatWarehouse findById(Integer id);

    CatWarehouse delete(Integer id);

    CatWarehouse create(CatWarehouseDTO dto);

    CatWarehouse updateStatus(CatWarehouseDTO dto);

}
