package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import com.smart.warehouse.entity.WhWarehouseEntity;
import com.smart.warehouse.model.dto.WarehouseDTO;

import java.util.List;

@Mapper
public interface WarehouseMapper {
    WarehouseMapper INSTANCE = Mappers.getMapper(WarehouseMapper.class);

    @Mapping(target = "gLCode" , source = "GLCode")
    WhWarehouseEntity toEntity (WarehouseDTO dtos);

    @Mapping(target = "gLCode" , source = "GLCode")
    WarehouseDTO toDto (WhWarehouseEntity dtos);

    @Mapping(target = "gLCode" , source = "GLCode")
    List<WhWarehouseEntity> toListEntity (List<WarehouseDTO> dtos);

    @Mapping(target = "gLCode" , source = "GLCode")
    List<WarehouseDTO> toListDto (List<WhWarehouseEntity> dtos);
}
