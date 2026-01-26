package com.smart.inventory.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class ExportWarehouseInventoryResponseV2 {

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Response {
        private Integer stt;

        private String commodityCategoryLevel1Code; // Mã HHDV c1
        private String commodityCategoryLevel2Code; // Mã HHDV c2
        private String commodityCategoryLevel1Name; // Tên HHDV c1
        private String commodityCategoryLevel2Name; // Tên HHDV c2
        private String unit; // Đơn vị tính
        private String bqUnitPrice; // Đơn giá BQ
        private Integer quantity; // Số lượng
        private String amount; // Thành tiền

        private String commodityCategoryLevel0Code;

        private Integer organizationId;
        private String warehouseCode;
        private String warehouseName;
        private String checkLead;
    }

}


