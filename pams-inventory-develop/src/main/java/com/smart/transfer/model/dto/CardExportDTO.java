package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardExportDTO {
    private String code;
    private String name;
    private String location;
    private Integer totalQuantity;

    public void addQuantity(Integer quantity) {
        if (quantity != null) {
            this.totalQuantity = (this.totalQuantity == null ? 0 : this.totalQuantity) + quantity;
        }
    }
}