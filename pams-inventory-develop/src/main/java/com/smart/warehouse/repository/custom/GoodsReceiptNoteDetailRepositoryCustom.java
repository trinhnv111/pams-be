package com.smart.warehouse.repository.custom;

import org.springframework.data.domain.Page;
import com.smart.warehouse.model.request.GoodsReceiptNoteDetailSearchRequest;
import com.smart.warehouse.model.response.GoodsReceiptNoteDetailResponse;

public interface GoodsReceiptNoteDetailRepositoryCustom {
    Page<GoodsReceiptNoteDetailResponse> search(GoodsReceiptNoteDetailSearchRequest request);
}