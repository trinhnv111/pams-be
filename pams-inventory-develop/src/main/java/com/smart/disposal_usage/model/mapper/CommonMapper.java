package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import com.smart.disposal_usage.model.dto.CommonDto;
import com.smart.disposal_usage.model.entity.DisposalCommon;

import java.util.List;

@Mapper
public interface CommonMapper {
    CommonMapper INSTANCE = Mappers.getMapper(CommonMapper.class);

    DisposalCommon toEntity(CommonDto dtos);

    CommonDto toDto(DisposalCommon dtos);

    List<DisposalCommon> toListEntity(List<CommonDto> dtos);

    List<CommonDto> toListDto(List<DisposalCommon> dtos);
}
