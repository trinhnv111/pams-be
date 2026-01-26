package com.smart.transfer.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferDCTransferOrder;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.dto.DcTransferDetailDTO;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.transfer.model.dto.TransferInventoryDTO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mapper
public interface DcTransferMapper {
    DcTransferMapper INSTANCE = Mappers.getMapper(DcTransferMapper.class);

    DcTransferOrderDTO toDcTransferOrderDTO(TransferDCTransferOrder e);

    List<DcTransferOrderDTO> toListDcTransferOrderDTO(List<TransferDCTransferOrder> list);

    TransferDCTransferOrder toDCTransferOrder(DcTransferOrderDTO e);

    List<TransferDCTransferOrder> toListDCTransferOrder(List<DcTransferOrderDTO> list);


    DcTransferDetailDTO toDcTransferDetailDTO(TransferDCTransferDetail e);

    List<DcTransferDetailDTO> toListDcTransferDetailDTO(List<TransferDCTransferDetail> list);

    @Mapping(source = "quantity", target = "inventoryQuantity")
    TransferDCTransferDetail toDCTransferDetail(DcTransferDetailDTO e);

    List<TransferDCTransferDetail> toListDCTransferDetail(List<DcTransferDetailDTO> list);

    DcTransferDetailDTO inventoryToDcTransferDetailDTO(TransferInventory e);


    TransferInventoryDTO inventoryToTransferInventoryDTO(TransferInventory e);

    List<TransferInventoryDTO> listInventoryToListInventoryDTO(List<TransferInventory> e);

    /// 06/05/2025 MKHAI BEGINNNNNNN
    default String map(List<String> value) {
        return value == null ? null : String.join(",", value);
    }

    default List<String> map(String value) {
        return (value == null || value.isEmpty()) ? new ArrayList<>() : Arrays.asList(value.split(","));
    }
    /// 06/05/2025 MKHAI ENDDDDDDDDD

    TransferInventory cloneInventory(TransferInventory e);
    List<TransferInventory> clonelstInventory(List<TransferInventory> e);


}
