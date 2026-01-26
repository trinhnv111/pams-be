package com.smart.warehouse.mapper;

import com.smart.mapper.EntityMapper;
import org.mapstruct.Mapper;
import com.smart.warehouse.entity.WhAttachmentEntity;
import com.smart.warehouse.model.dto.AttachmentDTO;
@Mapper(componentModel = "spring")
public interface AttachmentMapper extends EntityMapper<AttachmentDTO, WhAttachmentEntity> {
}
