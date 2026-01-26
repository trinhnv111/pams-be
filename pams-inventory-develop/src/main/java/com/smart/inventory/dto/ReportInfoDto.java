package com.smart.inventory.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ReportInfoDto {

    private String dateNow;
    private String dateFeature;
    private String orgName;
    private String warehouseCode;
    private String warehouseName;
    private String commodityCode;
    private String commodityName;
    private String userName;
    private String currentTime;

}

