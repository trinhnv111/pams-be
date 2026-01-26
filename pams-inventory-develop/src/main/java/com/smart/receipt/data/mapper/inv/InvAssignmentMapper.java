package com.smart.receipt.data.mapper.inv;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.factory.Mappers;
import com.smart.receipt.data.entity.inv.InvAssignment;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface InvAssignmentMapper {

  InvAssignmentMapper INSTANCE = Mappers.getMapper(InvAssignmentMapper.class);

  @Mapping(ignore = true, target = "id")
  void merge(InvAssignment src, @MappingTarget InvAssignment dst);
}
