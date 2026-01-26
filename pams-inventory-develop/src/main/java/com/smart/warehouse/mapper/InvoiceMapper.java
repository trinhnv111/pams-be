package com.smart.warehouse.mapper;

import org.mapstruct.Mapper;
import com.smart.mapper.EntityMapper;
import com.smart.warehouse.entity.WhInvoiceEntity;
import com.smart.warehouse.model.dto.InvoiceDTO;

@Mapper(componentModel = "spring")
public interface InvoiceMapper extends EntityMapper<InvoiceDTO, WhInvoiceEntity> {
}
