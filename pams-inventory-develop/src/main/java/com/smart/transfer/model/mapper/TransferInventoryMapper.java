package com.smart.transfer.model.mapper;

import com.smart.transfer.entity.TransferInventory;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;


@Mapper
public interface TransferInventoryMapper {
    TransferInventoryMapper INSTANCE = Mappers.getMapper(TransferInventoryMapper.class);

    TransferInventory cloneEntity (TransferInventory transferInventory);
    List<TransferInventory> cloneEntity (List<TransferInventory> transferInventory);

}
