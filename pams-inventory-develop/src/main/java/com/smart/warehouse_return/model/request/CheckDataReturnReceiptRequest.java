package com.smart.warehouse_return.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CheckDataReturnReceiptRequest {
    private Integer returnReceiptId;
    private Integer warehouseId; // ID của kho nhận
    private List<ReturnReceiptDetailRequest> returnReceiptDetails;
    private List<ReturnReceiptDetailRequest2> returnReceiptDetails2;

    @Getter
    @Setter
    @AllArgsConstructor
    public static class ReturnReceiptDetailRequest {

        private Integer id;

        private String tagReturn; // Mã thẻ tái nhập

        private Integer commodityTypeCategoryId; // Mã loại hàng hóa


    }

    @Getter
    @Setter
    public static class ReturnReceiptDetailRequest2 {
        private Integer id;
        private Integer commodityTypeCategoryId; // Mã loại hàng hóa


    }

}
