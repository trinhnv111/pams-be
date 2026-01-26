package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.GoodsInventoryDTO;
import com.smart.disposal_usage.model.entity.DisposalInventory;

import java.util.List;

@Mapper
public interface InventoryMapper {
    InventoryMapper INSTANCE = Mappers.getMapper(InventoryMapper.class);

    DisposalInventory toEntity (GoodsInventoryDTO dtos);
    GoodsInventoryDTO toDto (DisposalInventory dtos);
    List<DisposalInventory> toListEntity (List<GoodsInventoryDTO> dtos);
    List<GoodsInventoryDTO> toListDto (List<DisposalInventory> dtos);
    DisposalUsageDetailsDto toDisposalUsageDetailsDto(DisposalInventory inventory);
    DisposalInventory cloneEntity (DisposalInventory entity);

}
