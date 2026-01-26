package com.smart.warehouse_return.model.dto;

public interface ReturnReceiptGeneralInformationProjection {
    String getCode();
    String getReturnBase();
    String getWarehouseName();
    String getReturnReason();
    String getTypeID();
    Integer getStatus();
    
    // Thông tin người ký - Đề nghị hạch toán
    String getProposerName();
    String getUnitHeadName();
    String getDirectorName();
    
    // Thông tin người ký - Bảng kê hoàn phí
    String getFeeCreatorName();
    String getDeputyName();
}