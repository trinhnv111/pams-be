package com.smart.transfer.mapper;

import org.mapstruct.Mapper;
import com.smart.mapper.EntityMapper;
import com.smart.transfer.entity.TransferTransferDetail;
import com.smart.transfer.model.dto.InvTransferDetailDTO;

@Mapper(componentModel = "spring")
public interface TransferOrderDetailMapper extends EntityMapper<InvTransferDetailDTO, TransferTransferDetail> {
}