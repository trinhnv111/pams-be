package com.smart.warehouse_return.repository.custom;

import org.springframework.data.domain.Page;
import com.smart.warehouse_return.model.dto.ReturnReceiptDto;
import com.smart.warehouse_return.model.request.ReturnReceiptRequest;

import java.util.List;

public interface RrReturnReceiptRepositoryCustom {
    Page<ReturnReceiptDto> search(ReturnReceiptRequest request);
    List<ReturnReceiptDto> searchAll(ReturnReceiptRequest request);
}
