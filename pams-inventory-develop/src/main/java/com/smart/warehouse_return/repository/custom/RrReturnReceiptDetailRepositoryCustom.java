package com.smart.warehouse_return.repository.custom;

import org.springframework.data.domain.Page;
import com.smart.warehouse_return.model.dto.ReturnReceiptDetailDto;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;

public interface RrReturnReceiptDetailRepositoryCustom {
    Page<ReturnReceiptDetailDto> search(ReturnReceiptDetailSearchRequest request);
}