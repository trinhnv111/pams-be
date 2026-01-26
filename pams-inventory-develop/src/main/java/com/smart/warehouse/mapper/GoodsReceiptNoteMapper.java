package com.smart.warehouse.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import com.smart.mapper.EntityMapper;
import com.smart.warehouse.entity.WhGoodsReceiptNoteEntity;
import com.smart.warehouse.model.dto.GoodsReceiptNoteDTO;

@Mapper(componentModel = "spring", uses = {GoodsReceiptNoteDetailMapper.class})
public interface GoodsReceiptNoteMapper extends EntityMapper<GoodsReceiptNoteDTO, WhGoodsReceiptNoteEntity> {

    @Override
    @Mapping(target = "goodsReceiptNoteDetails", source = "goodsReceiptNoteDetails")
    GoodsReceiptNoteDTO toDto(WhGoodsReceiptNoteEntity entity);

    @Override
    @Mapping(target = "goodsReceiptNoteDetails", source = "goodsReceiptNoteDetails")
    WhGoodsReceiptNoteEntity toEntity(GoodsReceiptNoteDTO dto);
}