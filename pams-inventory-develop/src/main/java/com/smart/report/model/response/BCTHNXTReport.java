package com.smart.report.model.response;

public interface BCTHNXTReport {
    String getProductType();                // Loại sản phẩm
    String getCardTemplateName();           // Tên phôi thẻ
    String getNameCardPortal();             // Tên CardPortal
    String getMaterial();                   // Chất liệu
    Long getBeginningInventory();            // Dư đầu kỳ
    Long getQuantityInStock();               // SL nhập kho
    Long getQuantityPrintedSuccessfully();   // SL xuất in thành công
    Long getQuantityWithErrors();            // SL lỗi (lỗi phôi/in lỗi/test)
    Long getRemainingInventory();            // SL tồn kho
}

