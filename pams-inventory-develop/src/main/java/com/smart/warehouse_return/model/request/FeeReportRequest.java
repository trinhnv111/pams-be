package com.smart.warehouse_return.model.request;

import lombok.Data;

@Data
public class FeeReportRequest {
    private Integer returnReceiptId;
    private String creatorName;      // Lập bảng
    private String deputyName;       // Phó phòng
}

