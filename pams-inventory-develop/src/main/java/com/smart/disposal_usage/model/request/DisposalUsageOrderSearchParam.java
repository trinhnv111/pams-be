package com.smart.disposal_usage.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DisposalUsageOrderSearchParam {
    private String code;
    private String requestingUnit;
    private String warehouseType;
    private String recommendationSource;
    private String createdByID;
    private LocalDate createdDTG;
    private String status;
    private int page;
    private int size;
    private String keyword;
}
