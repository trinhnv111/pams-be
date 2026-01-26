package com.smart.transfer.mapper;

import com.smart.disposal_usage.model.mapper.DisposalUsageOrdersMapper;
import com.smart.transfer.entity.CardImportExcelTransferOrder;
import com.smart.transfer.model.dto.NormalCardImportDTO;
import com.smart.transfer.model.dto.TransferOrderGeneralInformationDTO;
import com.smart.transfer.model.dto.TransferOrderGeneralInformationDTOCustom;
import org.mapstruct.Mapper;
import com.smart.mapper.EntityMapper;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", uses = {TransferOrderDetailMapper.class})
public interface TransferOrderMapper extends EntityMapper<InvTransferOrderDTO, TransferTransferOrder> {
    TransferOrderMapper INSTANCE = Mappers.getMapper(TransferOrderMapper.class);

    @Override
//    @Mapping(target = "invTransferDetails", source = "whTransferDetails")
    InvTransferOrderDTO toDto(TransferTransferOrder entity);

    @Override
//    @Mapping(target = "whTransferDetails", source = "invTransferDetails")
    TransferTransferOrder toEntity(InvTransferOrderDTO dto);

    @Mapping(source = "index", target = "rowNum")
    CardImportExcelTransferOrder toEntity(NormalCardImportDTO dto);

    @Mapping(source = "index", target = "rowNum")
    List<CardImportExcelTransferOrder> toListEntity(List<NormalCardImportDTO> dto);

    TransferOrderGeneralInformationDTOCustom toCustom(
            TransferOrderGeneralInformationDTO source);

}