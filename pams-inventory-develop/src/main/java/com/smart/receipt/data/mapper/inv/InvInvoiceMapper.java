package com.smart.receipt.data.mapper.inv;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.factory.Mappers;
import com.smart.receipt.data.entity.inv.InvInvoice;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface InvInvoiceMapper {
  InvInvoiceMapper INSTANCE = Mappers.getMapper(InvInvoiceMapper.class);

  @Mapping(ignore = true, target = "id")
  void merge(InvInvoice src, @MappingTarget InvInvoice dst);
}
