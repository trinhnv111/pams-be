package com.smart.disposal_usage.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import com.smart.disposal_usage.model.dto.DisposalAttachmentDTO;
import com.smart.disposal_usage.model.entity.DisposalWhAttachmentEntity;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DisposalAttachmentMapper {
    DisposalAttachmentMapper INSTANCE = Mappers.getMapper(DisposalAttachmentMapper.class);

    DisposalWhAttachmentEntity toEntity(DisposalAttachmentDTO dto);

    DisposalAttachmentDTO toDto(DisposalWhAttachmentEntity entity);

    List<DisposalWhAttachmentEntity> toEntity(List<DisposalAttachmentDTO> dtoList);

    List<DisposalAttachmentDTO> toDto(List<DisposalWhAttachmentEntity> entityList);
}
