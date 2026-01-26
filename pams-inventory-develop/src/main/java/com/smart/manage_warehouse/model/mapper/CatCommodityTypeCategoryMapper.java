package com.smart.manage_warehouse.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import com.smart.manage_warehouse.entity.CatCommodityTypeCategory;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryDTO;

@Mapper
public interface CatCommodityTypeCategoryMapper {
    CatCommodityTypeCategoryMapper INSTANCE = Mappers.getMapper(CatCommodityTypeCategoryMapper.class);

    @Mapping(target = "commodityTypeCategoryId", ignore = true)
    @Mapping(target = "name", source = "nameLevel3")
    @Mapping(target = "level", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "approvalStatus", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdDTG", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    CatCommodityTypeCategory toEntity(CatCommodityTypeCategoryDTO dto);

    @Mapping(target = "commodityTypeCategoryId", ignore = true)
    @Mapping(target = "name", source = "nameLevel3")
    @Mapping(target = "level", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "approvalStatus", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdDTG", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    void updateEntityFromDTO(CatCommodityTypeCategoryDTO dto, @MappingTarget CatCommodityTypeCategory entity);

    @Mapping(target = "nameLevel3", source = "name")
    @Mapping(target = "nameLevel2", ignore = true)
    @Mapping(target = "feeCode", ignore = true)
    CatCommodityTypeCategoryDTO toDTO(CatCommodityTypeCategory entity);
}
