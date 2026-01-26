package com.smart.warehouse_return.mapper;

import com.smart.warehouse_return.entity.RrWarehouse;
import com.smart.warehouse_return.model.dto.RrWarehouseDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RrWarehouseMapper {
    RrWarehouseMapper INSTANCE = Mappers.getMapper(RrWarehouseMapper.class);

    RrWarehouseDto toDto(RrWarehouse entity);
    List<RrWarehouseDto> toLstDto(List<RrWarehouse> entityList);
}
