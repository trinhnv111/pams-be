package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import com.smart.disposal_usage.model.dto.DisposalUsageOrdersDto;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;

import java.util.List;

@Mapper
public interface DisposalUsageOrdersMapper {
    DisposalUsageOrdersMapper INSTANCE = Mappers.getMapper(DisposalUsageOrdersMapper.class);

    DisposalWhDisposalUsageOrders toEntity (DisposalUsageOrdersDto dtos);
    DisposalUsageOrdersDto toDto (DisposalWhDisposalUsageOrders dtos);
    List<DisposalWhDisposalUsageOrders> toListEntity (List<DisposalUsageOrdersDto> dtos);
    List<DisposalUsageOrdersDto> toListDto (List<DisposalWhDisposalUsageOrders> dtos);

}
