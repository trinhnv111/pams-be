package com.smart.warehouse.model.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.Status;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoodsReceiptNoteDetailResponse  implements Serializable {
    // Các trường ID tham chiếu giữ nguyên
    Integer goodsReceiptNoteDetailId;
    Integer goodsReceiptNoteId;
    Integer assignmentId;
    Status status;
    Integer type;

    // Thông tin nhà cung cấp từ BBBG
    Integer supplierId;
    String supplierName;

    // Thông tin tham chiếu
    String assignmentNo;
    String assignmentCode;
    LocalDateTime signDTG;

    // Thông tin nhóm hàng hóa vận tải
    Integer commodityTypeCategoryIdL1;
    String commodityCodeL1;
    String commodityNameL1;
    Integer commodityTypeCategoryIdL2;
    String commodityCodeL2;
    String commodityNameL2;

    // Số lượng và giá trị
    Integer handoverQuantity;        // Số lượng bàn giao
    BigDecimal priceBeforeVat;       // Đơn giá trước VAT
    BigDecimal totalAmountBeforeVat; // Thành tiền trước VAT
    BigDecimal vat;                  // Giữ nguyên VAT%

    // Thông tin thực nhận
    Integer actualReceivedQuantity;   // Số lượng thực nhận
    BigDecimal actualTotalBeforeVat;  // Thành tiền thực nhận trước VAT

    Integer assignmentProductId;
}
