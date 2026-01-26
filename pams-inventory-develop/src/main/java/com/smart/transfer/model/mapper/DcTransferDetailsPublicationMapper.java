package com.smart.transfer.model.mapper;

import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;
import com.smart.transfer.mapper.DcTransferMapper;
import com.smart.transfer.model.dto.DcTransferDetailsPublicationDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface DcTransferDetailsPublicationMapper {
    DcTransferDetailsPublicationMapper INSTANCE = Mappers.getMapper(DcTransferDetailsPublicationMapper.class);

    DcTransferDetailsPublicationEntity toEntity (DcTransferDetailsPublicationDTO dto);
    List<DcTransferDetailsPublicationEntity> toListEntity (List<DcTransferDetailsPublicationDTO> dto);

}
