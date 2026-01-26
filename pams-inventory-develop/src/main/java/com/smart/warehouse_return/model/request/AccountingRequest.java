package com.smart.warehouse_return.model.request;

import lombok.Data;

@Data
public class AccountingRequest {
    private Integer returnReceiptId;
    private String proposerName;      // Người đề nghị (1)
    private String unitHeadName;      // Phụ trách đơn vị (2)
    private String directorName;      // Lãnh đạo (3)
}

