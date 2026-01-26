package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import com.smart.disposal_usage.model.dto.CommonDto;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.model.response.OptionSelectBox;

import java.util.List;

@Mapper
public interface OptionSelectBoxMapper {

    OptionSelectBoxMapper INSTANCE = Mappers.getMapper(OptionSelectBoxMapper.class);

    @Mapping(source = "commonCode", target = "value")
    @Mapping(source = "commonName", target = "label")
    OptionSelectBox toOptionSelectBox(CommonDto commonDto);

    @Mapping(source = "commonCode", target = "value")
    @Mapping(source = "commonName", target = "label")
    List<OptionSelectBox> toListOptionSelectBox(List<CommonDto> commonDto);

    @Mapping(source = "code", target = "value")
    @Mapping(source = "name", target = "label")
    OptionSelectBox commodityTypeCategoryToOptionSelectBox(DisposalCommodityTypeCategory data);

    @Mapping(source = "code", target = "value")
    @Mapping(source = "name", target = "label")
    List<OptionSelectBox> commodityTypeCategoryToListOptionSelectBox(List<DisposalCommodityTypeCategory> data);

    @Mapping(source = "inventoryId", target = "value")
    @Mapping(source = "commodityNameL2", target = "label")
    OptionSelectBox disposalInventoryToOptionSelectBox(DisposalInventory data);

    @Mapping(source = "inventoryId", target = "value")
    @Mapping(source = "commodityNameL2", target = "label")
    List<OptionSelectBox> disposalInventoryToListOptionSelectBox(List<DisposalInventory> data);

}
