package com.smart.receipt.data.mapper.inv;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.factory.Mappers;
import com.smart.receipt.data.entity.inv.InvAssignment;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNoteDetail;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface InvGoodsReceiptNoteMapper {

    InvGoodsReceiptNoteMapper INSTANCE = Mappers.getMapper(InvGoodsReceiptNoteMapper.class);

    @Mapping(ignore = true, target = "id")
    void merge(InvGoodsReceiptNote src, @MappingTarget InvGoodsReceiptNote dst);

    @Mapping(ignore = true, target = "id")
    @Mapping(ignore = true, target = "updatedDTG")
    @Mapping(ignore = true, target = "updatedBy")
    @Mapping(ignore = true, target = "createdDTG")
    @Mapping(ignore = true, target = "createdBy")
    @Mapping(ignore = true, target = "status")
    @Mapping(ignore = true, target = "createdFullName")
    void copyFrom(InvAssignment ass, @MappingTarget InvGoodsReceiptNote dst);

    @Mapping(ignore = true, target = "id")
    @Mapping(ignore = true, target = "updatedDTG")
    @Mapping(ignore = true, target = "updatedBy")
    @Mapping(ignore = true, target = "createdDTG")
    @Mapping(ignore = true, target = "createdBy")
    @Mapping(ignore = true, target = "status")
    @Mapping(source = "signDTGInstant", target = "signDTG")
    void copyFromAssToDetail(InvAssignment ass, @MappingTarget InvGoodsReceiptNoteDetail dst);
}
