package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailMapPublicationDto;
import com.smart.disposal_usage.model.dto.PublicationDetailLiquidationDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;
import com.smart.disposal_usage.model.entity.DisposalWhPublicationDetail;

import java.util.List;

@Mapper
public interface WhPublicationDetailMapper {
    WhPublicationDetailMapper INSTANCE = Mappers.getMapper(WhPublicationDetailMapper.class);

    /// HoanNNT - SSVN - 24/04 - BUG-C0425-0275 - PENTEST
    @Mapping(target = "createdBy" , ignore = true)
    @Mapping(target = "createdDTG" , ignore = true)
    @Mapping(target = "updatedBy" , ignore = true)
    @Mapping(target = "updatedDTG" , ignore = true)
    DisposalWhPublicationDetail toEntity (WhPublicationDetailDto dtos);
    DisposalWhPublicationDetail dtoToEntity (PublicationDetailLiquidationDto dtos);

    @Mapping(target = "remainQuantity" , source = "quantity")
    WhPublicationDetailDto toDto (DisposalWhPublicationDetail dtos);
    List<DisposalWhPublicationDetail> toListEntity (List<WhPublicationDetailDto> dtos);

    @Mapping(target = "remainQuantity" , source = "quantity")
    List<WhPublicationDetailDto> toListDto (List<DisposalWhPublicationDetail> dtos);

    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "orderID" , ignore = true)
    DisposalWhPublicationDetail clone (DisposalWhPublicationDetail dtos);

    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "orderID" , ignore = true)
    List<DisposalWhPublicationDetail> clone (List<DisposalWhPublicationDetail> dtos);

    WhPublicationDetailDto clone (WhPublicationDetailDto dtos);

    DisposalUsageDetailMapPublicationDto cloneDisposalUsageDetailMapPublicationDto (DisposalUsageDetailMapPublicationDto dto);
    List<DisposalUsageDetailMapPublicationDto> cloneLstDisposalUsageDetailMapPublicationDto (List<DisposalUsageDetailMapPublicationDto> dto);

}


