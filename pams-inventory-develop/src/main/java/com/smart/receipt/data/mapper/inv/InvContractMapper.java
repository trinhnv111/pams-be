package com.smart.receipt.data.mapper.inv;

import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.factory.Mappers;
import com.smart.receipt.data.entity.inv.InvContract;
import com.smart.receipt.data.model.response.inv.ContractResponse;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface InvContractMapper {

  InvContractMapper INSTANCE = Mappers.getMapper(InvContractMapper.class);

  ContractResponse convert(InvContract contract);
}
