package com.smart.disposal_usage.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DisposalUsageDetailsSearchParam {
    private String wareHouseID;
    private String keyword;
    private int page;
    private int size;
    private String code;
    private String action;
}
