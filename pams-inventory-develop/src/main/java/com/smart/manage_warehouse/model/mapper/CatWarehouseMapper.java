package com.smart.manage_warehouse.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatWarehouseDTO;


@Mapper
public interface CatWarehouseMapper {
    CatWarehouseMapper INSTANCE = Mappers.getMapper(CatWarehouseMapper.class);

    CatWarehouse toEntity(CatWarehouseDTO dtos);

    @Mapping(target = "warehouseId", ignore = true)
    // fix bug 17/4/2025 (MBBBBBBBBBB) - begin
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "approvalStatus", ignore = true)
        // fix bug 17/4/2025 (MBBBBBBBBBB) - end
    void updateEntityFromDTO(CatWarehouseDTO dto, @MappingTarget CatWarehouse entity);

}
