package com.smart.receipt.data.repository.inv;

import com.smart.receipt.data.dto.InvGoodsReceiptNoteDetailCustom;
import com.smart.receipt.data.entity.inv.report.ViewGoodsReceiptCard;
import com.smart.receipt.data.model.request.inv.InvReportRequest;

import java.util.List;

public interface InvNativeQueryRepository {

    List<InvGoodsReceiptNoteDetailCustom> getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(List<Long> ids,Integer contractId);
    List<InvGoodsReceiptNoteDetailCustom> getListGoodsReceiptNoteDetailActiveByContractId(Integer contractId);

    List<ViewGoodsReceiptCard> getReceiptCards (InvReportRequest request);

}


