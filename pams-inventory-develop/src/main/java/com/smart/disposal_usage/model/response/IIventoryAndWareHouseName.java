package com.smart.disposal_usage.model.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
// 24/04/2025 BUG-C0425-0260 BEGINNNNNNNNNNN
public class IIventoryAndWareHouseName {
    private Long wareHouseId;
    private String wareHouseName;
    private String commodityNameL2;
    private String commodityCodeL2;

    public IIventoryAndWareHouseName(Long wareHouseId, String wareHouseName, String commodityNameL2, String commodityCodeL2) {
        this.wareHouseId = wareHouseId;
        this.wareHouseName = wareHouseName;
        this.commodityNameL2 = commodityNameL2;
        this.commodityCodeL2 = commodityCodeL2;
    }
}
// 24/04/2025 BUG-C0425-0260 ENDDDDDDDDDDDD


