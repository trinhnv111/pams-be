package com.smart.transfer.mapper;

import org.mapstruct.Mapper;
import com.smart.mapper.EntityMapper;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.dto.TransferOrderDTO;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TransferOrderRequestMapper extends EntityMapper<TransferOrderDTO, TransferTransferOrder> {

    TransferOrderRequestMapper INSTANCE = Mappers.getMapper(TransferOrderRequestMapper.class);
    TransferOrderDTO toDto(TransferTransferOrder entity);
    TransferTransferOrder toEntity(TransferOrderDTO dto);
}
