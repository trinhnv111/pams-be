package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageDetails;

import java.util.List;

@Mapper
public interface DisposalUsageDetailsMapper {
    DisposalUsageDetailsMapper INSTANCE = Mappers.getMapper(DisposalUsageDetailsMapper.class);

    @Mapping(source = "idDisposalUsageDetails", target = "id")
    @Mapping(source = "feeCode", target = "codeFee")
    @Mapping(source = "isCheck", target = "withPublication")
    @Mapping(source = "remainQuantity", target = "quantity")
    /// HoanNNT - SSVN - 24/04 - BUG-C0425-0275 - PENTEST
    @Mapping(target = "createdBy" , ignore = true)
    @Mapping(target = "createdDTG" , ignore = true)
    @Mapping(target = "updatedBy" , ignore = true)
    @Mapping(target = "updatedDTG" , ignore = true)
    DisposalWhDisposalUsageDetails toEntity (DisposalUsageDetailsDto dtos);

    @Mapping(source = "inventoryId",target = "inventoryId")
    @Mapping(source = "codeFee", target = "feeCode")
    @Mapping(source = "id", target = "idDisposalUsageDetails")
    DisposalUsageDetailsDto toDto (DisposalWhDisposalUsageDetails dtos);

    @Mapping(source = "idDisposalUsageDetails", target = "id")
    @Mapping(source = "feeCode", target = "codeFee")
    List<DisposalWhDisposalUsageDetails> toListEntity (List<DisposalUsageDetailsDto> dtos);

    @Mapping(source = "codeFee", target = "feeCode")
    @Mapping(source = "id", target = "idDisposalUsageDetails")
    List<DisposalUsageDetailsDto> toListDto (List<DisposalWhDisposalUsageDetails> dtos);

    @Mapping(source = "wareHouseID", target = "warehouseID")
    DisposalUsageDetailsDto inventoryToDisposalUsageDetails (InventoryDto dtos);

    @Mapping(source = "wareHouseID", target = "warehouseID")
    List<DisposalUsageDetailsDto> inventoryToDisposalUsageDetails (List<InventoryDto> dtos);

    DisposalUsageDetailsDto cloneDto (DisposalUsageDetailsDto dtos);

    List<DisposalUsageDetailsDto> cloneLstDtos (List<DisposalUsageDetailsDto> dtos);

}


