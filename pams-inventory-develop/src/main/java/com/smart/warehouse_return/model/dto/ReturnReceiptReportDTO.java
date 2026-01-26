package com.smart.warehouse_return.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnReceiptReportDTO {
    private String nameCardPortal;
    private Long quantity;
}
