package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmbCardExportDTO {
    private String materialType; //Loại vật tư
    private String productCode; //Mã hàng
    private String productName; //Tên sản phẩm
    private String Unit; //ĐVT
    private Integer quantity; //Ghi chú
}
