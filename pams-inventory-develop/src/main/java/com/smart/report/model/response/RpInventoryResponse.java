package com.smart.report.model.response;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RpInventoryResponse {
    private Integer commodityTypeCategoryID;
    private Integer wareHouseID;
    private String commodityNameL2;
}
