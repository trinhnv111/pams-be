package com.smart.warehouse.mapper;

import org.mapstruct.Mapper;
import com.smart.mapper.EntityMapper;
import com.smart.warehouse.entity.WhGoodsReceiptNoteDetailEntity;
import com.smart.warehouse.model.dto.GoodsReceiptNoteDetailDTO;

@Mapper(componentModel = "spring")
public interface GoodsReceiptNoteDetailMapper extends EntityMapper<GoodsReceiptNoteDetailDTO, WhGoodsReceiptNoteDetailEntity> {
}