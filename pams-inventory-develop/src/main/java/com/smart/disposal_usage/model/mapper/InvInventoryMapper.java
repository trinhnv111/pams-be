package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageDetails;

import java.util.List;

@Mapper
public interface InvInventoryMapper {
    InvInventoryMapper INSTANCE = Mappers.getMapper(InvInventoryMapper.class);

    DisposalInventory toEntity (InventoryDto dtos);

    @Mapping(target = "totalAmount" , ignore = true)
    InventoryDto toDto (DisposalInventory dtos);

    List<DisposalInventory> toListEntity (List<InventoryDto> dtos);

    List<InventoryDto> toListDto (List<DisposalInventory> dtos);

    @Mapping(source = "id",target = "idDisposalUsageDetails")
    @Mapping(source = "codeFee",target = "feeCode")
    @Mapping(source = "withPublication", target = "isCheck")
    @Mapping(source = "warehouseID", target = "wareHouseID")/// HoanNNT - SSV - 15/05
    InventoryDto toDto (DisposalWhDisposalUsageDetails dtos);

    @Mapping(source = "id",target = "idDisposalUsageDetails")
    @Mapping(source = "codeFee",target = "feeCode")
    @Mapping(source = "withPublication", target = "isCheck")
    @Mapping(source = "warehouseID", target = "wareHouseID")/// HoanNNT - SSV - 15/05
    List<InventoryDto> whDisposalUsageDetailsToListDto (List<DisposalWhDisposalUsageDetails> dtos);

    InventoryDto clone (InventoryDto dtos);
    List<InventoryDto> clone (List<InventoryDto> dtos);

}
