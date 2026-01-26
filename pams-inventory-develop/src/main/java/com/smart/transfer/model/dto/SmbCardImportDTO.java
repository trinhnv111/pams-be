package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class  SmbCardImportDTO {
    private Integer transferDetailId;
    private String code; // Mã hàng hóa (tương ứng với Code trong TransferCommodityTypeCategory)
    private String name; // Tên hàng hóa (tương ứng với Name trong TransferCommodityTypeCategory)
    private Integer quantityOrder; // Số lượng
    private Integer quantityTransfer; // Số lượng đã điều chuyển
    private Integer remainingQuantity; // Số lượng còn lại (tính bằng QuantityOrder - QuantityTransfer)
    private Integer index; // Chỉ số dòng (dùng trong import)
    private boolean transfer;
    private String nameCardPortal;
}
