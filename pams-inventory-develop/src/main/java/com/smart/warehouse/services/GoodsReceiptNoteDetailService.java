package com.smart.warehouse.services;

import org.springframework.data.domain.Page;
import com.smart.warehouse.model.request.GoodsReceiptNoteDetailSearchRequest;
import com.smart.warehouse.model.response.GoodsReceiptNoteDetailResponse;

public interface GoodsReceiptNoteDetailService {
    Page<GoodsReceiptNoteDetailResponse> search(GoodsReceiptNoteDetailSearchRequest request);
    byte[] exportExcel(Integer goodsReceiptNoteId, String searchText);
//    GoodsReceiptNoteDetailDTO update(Long id, GoodsReceiptNoteDetailRequest request);
//    void delete(Long id);
}
