package com.smart.warehouse.services;

import com.smart.warehouse.model.dto.GoodsReceiptNoteDTO;

public interface GoodsReceiptNoteService {
    GoodsReceiptNoteDTO getDetail(Integer id);
    void delete(Integer id);
    void handleUpdateStatus(Long goodReceiptNoteId, int status);
}
